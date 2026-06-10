package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.component.DocumentParserService;
import com.ruoyi.system.component.EmbeddingService;
import com.ruoyi.system.component.MilvusClient;
import com.ruoyi.system.component.MilvusClient.DocumentChunk;
import com.ruoyi.system.component.MinioStorageService;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.RagKnowledgeFile;
import com.ruoyi.system.domain.RagVectorTask;
import com.ruoyi.system.domain.vo.RagCapacityVO;
import com.ruoyi.system.mapper.RagCapacityMapper;
import com.ruoyi.system.mapper.RagKnowledgeBaseMapper;
import com.ruoyi.system.mapper.RagKnowledgeFileMapper;
import com.ruoyi.system.mapper.RagVectorTaskMapper;
import com.ruoyi.system.service.IRagKnowledgeService;
import com.ruoyi.system.service.IVectorTaskService;

/**
 * RAG文件上传与异步向量化任务
 */
@Service
public class VectorTaskServiceImpl implements IVectorTaskService
{
    private static final Logger log = LoggerFactory.getLogger(VectorTaskServiceImpl.class);
    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024L;

    @Autowired
    private RagKnowledgeBaseMapper kbMapper;

    @Autowired
    private RagKnowledgeFileMapper fileMapper;

    @Autowired
    private RagVectorTaskMapper taskMapper;

    @Autowired
    private RagCapacityMapper capacityMapper;

    @Autowired
    private MinioStorageService storageService;

    @Autowired
    private DocumentParserService documentParserService;

    @Autowired
    private MilvusClient milvusClient;

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    @Lazy
    private IVectorTaskService self;

    @Autowired
    private IRagKnowledgeService ragKnowledgeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RagKnowledgeFile uploadFile(Long kbId, MultipartFile file, Long userId)
    {
        RagKnowledgeBase kb = kbMapper.selectById(kbId);
        if (kb == null)
        {
            throw new ServiceException("知识库不存在: " + kbId);
        }
        ragKnowledgeService.assertCanEditKb(kbId, userId);
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("上传文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE)
        {
            throw new ServiceException("文件大小超过限制（最大20MB）");
        }
        String originalFilename = file.getOriginalFilename();
        String fileType = documentParserService.extractFileType(originalFilename);
        if (!documentParserService.isSupported(fileType))
        {
            throw new ServiceException("不支持的文件类型: " + fileType);
        }
        RagCapacityVO capacity = ragKnowledgeService.getCapacity(userId);
        if (capacity.getUsedCapacity() + file.getSize() > capacity.getTotalCapacity())
        {
            throw new ServiceException("容量已用尽，请升级套餐");
        }
        String storagePath;
        try
        {
            storagePath = storageService.store(kbId, originalFilename, file);
        }
        catch (Exception e)
        {
            throw new ServiceException("文件存储失败: " + e.getMessage());
        }
        Long fileId = generateId();
        RagKnowledgeFile fileEntity = new RagKnowledgeFile();
        fileEntity.setId(fileId);
        fileEntity.setKbId(kbId);
        fileEntity.setFileName(originalFilename);
        fileEntity.setFileType(fileType);
        fileEntity.setFileSize(file.getSize());
        fileEntity.setMinioPath(storagePath);
        fileEntity.setParseStatus(0);
        fileEntity.setVectorStatus(0);
        fileEntity.setVectorCount(0);
        fileEntity.setChunks(0);
        fileEntity.setCreateBy(userId);
        fileEntity.setCreateTime(new Date());
        fileMapper.insert(fileEntity);

        kb.setFileCount(kb.getFileCount() != null ? kb.getFileCount() + 1 : 1);
        kb.setTotalSize(kb.getTotalSize() != null ? kb.getTotalSize() + file.getSize() : file.getSize());
        kb.setUpdateBy(userId);
        kbMapper.update(kb);
        capacityMapper.updateUsedCapacity("user", userId, file.getSize());

        Long taskId = generateId();
        RagVectorTask task = new RagVectorTask();
        task.setId(taskId);
        task.setKbId(kbId);
        task.setFileId(fileId);
        task.setTaskType("parse");
        task.setStatus(0);
        task.setChunkCount(0);
        task.setCreateTime(new Date());
        taskMapper.insert(task);

        fileEntity.setParseStatus(1);
        fileEntity.setVectorStatus(1);
        fileEntity.setUpdateBy(userId);
        fileMapper.update(fileEntity);

        self.executeParseTask(taskId);
        return fileEntity;
    }

    @Override
    @Async
    public void executeParseTask(Long taskId)
    {
        RagVectorTask task = taskMapper.selectById(taskId);
        if (task == null)
        {
            return;
        }
        task.setStatus(1);
        taskMapper.update(task);
        RagKnowledgeFile file = fileMapper.selectById(task.getFileId());
        RagKnowledgeBase kb = kbMapper.selectById(task.getKbId());
        if (file == null || kb == null)
        {
            finishTaskFailed(task, file, "文件或知识库不存在");
            return;
        }
        try
        {
            byte[] rawBytes = storageService.read(file.getMinioPath());
            String text = documentParserService.extractText(file.getFileType(), rawBytes);
            List<String> chunks = documentParserService.chunkText(text, 800);
            file.setChunks(chunks.size());
            if (chunks.isEmpty())
            {
                file.setParseStatus(2);
                file.setVectorStatus(2);
                file.setVectorCount(0);
                fileMapper.update(file);
                finishTaskSuccess(task, 0);
                return;
            }
            String collectionName = ensureCollectionName(kb);
            Map<String, Object> collResult = milvusClient.createCollection(collectionName,
                    kb.getEmbeddingDimension(), kb.getIndexType(), kb.getMetricType(),
                    "Knowledge base: " + kb.getName());
            String status = collResult.get("status") != null ? collResult.get("status").toString() : null;
            if ("error".equals(status))
            {
                throw new ServiceException("Milvus Collection不可用: " + collResult.get("error"));
            }
            int addedCount = 0;
            for (String chunk : chunks)
            {
                List<Float> embedding = embeddingService.embed(chunk);
                List<DocumentChunk> docs = new ArrayList<>();
                docs.add(new DocumentChunk(chunk, file.getId(), kb.getId(), embedding));
                Map<String, Object> addResult = milvusClient.addDocuments(collectionName, docs);
                if (addResult.get("error") != null)
                {
                    throw new ServiceException("Milvus写入失败: " + addResult.get("error"));
                }
                addedCount++;
            }
            file.setVectorCount(addedCount);
            file.setParseStatus(2);
            file.setVectorStatus(2);
            file.setParseError(null);
            file.setVectorError(null);
            fileMapper.update(file);
            kb.setVectorCount(kb.getVectorCount() != null ? kb.getVectorCount() + addedCount : addedCount);
            kbMapper.update(kb);
            finishTaskSuccess(task, addedCount);
            log.info("Vectorization done: fileId={}, vectors={}", file.getId(), addedCount);
        }
        catch (Exception e)
        {
            log.error("Parse task failed: taskId={}, error={}", taskId, e.getMessage(), e);
            finishTaskFailed(task, file, e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long fileId, Long userId)
    {
        RagKnowledgeFile file = fileMapper.selectById(fileId);
        if (file == null)
        {
            throw new ServiceException("文件不存在: " + fileId);
        }
        ragKnowledgeService.assertCanEditKb(file.getKbId(), userId);
        RagKnowledgeBase kb = kbMapper.selectById(file.getKbId());
        fileMapper.softDelete(fileId, userId);
        storageService.delete(file.getMinioPath());
        if (kb != null)
        {
            kb.setFileCount(Math.max(0, (kb.getFileCount() != null ? kb.getFileCount() : 1) - 1));
            kb.setTotalSize(Math.max(0L, (kb.getTotalSize() != null ? kb.getTotalSize() : file.getFileSize())
                    - file.getFileSize()));
            kb.setVectorCount(Math.max(0, (kb.getVectorCount() != null ? kb.getVectorCount() : file.getVectorCount())
                    - (file.getVectorCount() != null ? file.getVectorCount() : 0)));
            kb.setUpdateBy(userId);
            kbMapper.update(kb);
            if (StringUtils.hasText(kb.getCollectionName()))
            {
                milvusClient.deleteDocumentsByFileId(kb.getCollectionName(), fileId);
            }
        }
        if (file.getFileSize() != null && file.getFileSize() > 0)
        {
            capacityMapper.updateUsedCapacity("user", userId, -file.getFileSize());
        }
    }

    @Override
    public List<RagKnowledgeFile> listFiles(Long kbId)
    {
        return fileMapper.selectByKbId(kbId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reparseFile(Long fileId, Long userId)
    {
        RagKnowledgeFile file = fileMapper.selectById(fileId);
        if (file == null)
        {
            throw new ServiceException("文件不存在: " + fileId);
        }
        ragKnowledgeService.assertCanEditKb(file.getKbId(), userId);
        RagKnowledgeBase kb = kbMapper.selectById(file.getKbId());
        if (kb != null && StringUtils.hasText(kb.getCollectionName()))
        {
            milvusClient.deleteDocumentsByFileId(kb.getCollectionName(), fileId);
            if (file.getVectorCount() != null && file.getVectorCount() > 0)
            {
                kb.setVectorCount(Math.max(0, kb.getVectorCount() - file.getVectorCount()));
                kbMapper.update(kb);
            }
        }
        file.setParseStatus(1);
        file.setParseError(null);
        file.setVectorStatus(1);
        file.setVectorError(null);
        file.setVectorCount(0);
        file.setUpdateBy(userId);
        fileMapper.update(file);

        Long taskId = generateId();
        RagVectorTask task = new RagVectorTask();
        task.setId(taskId);
        task.setKbId(file.getKbId());
        task.setFileId(fileId);
        task.setTaskType("reparse");
        task.setStatus(0);
        task.setCreateTime(new Date());
        taskMapper.insert(task);
        self.executeParseTask(taskId);
    }

    private String ensureCollectionName(RagKnowledgeBase kb)
    {
        if (StringUtils.hasText(kb.getCollectionName()))
        {
            return kb.getCollectionName().trim();
        }
        String collectionName = "rag_user_" + kb.getCreateBy() + "_" + kb.getId();
        kb.setCollectionName(collectionName);
        if (kb.getEmbeddingDimension() == null)
        {
            kb.setEmbeddingDimension(1024);
        }
        kbMapper.update(kb);
        return collectionName;
    }

    private void finishTaskSuccess(RagVectorTask task, int chunkCount)
    {
        task.setStatus(2);
        task.setChunkCount(chunkCount);
        task.setFinishTime(new Date());
        taskMapper.update(task);
    }

    private void finishTaskFailed(RagVectorTask task, RagKnowledgeFile file, String error)
    {
        task.setStatus(3);
        task.setErrorMsg(error);
        task.setFinishTime(new Date());
        taskMapper.update(task);
        if (file != null)
        {
            file.setParseStatus(3);
            file.setVectorStatus(3);
            file.setParseError(error);
            file.setVectorError(error);
            fileMapper.update(file);
        }
    }

    private Long generateId()
    {
        long epochBase = 1577836800L;
        long timePart = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
