package com.singulo.agentmanager.server.service.impl;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.hslf.usermodel.HSLFSlideShow;
import org.apache.poi.hslf.usermodel.HSLFTextShape;
import org.apache.poi.sl.usermodel.Shape;
import org.apache.poi.sl.usermodel.Slide;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.jsoup.Jsoup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.common.util.ManagerSnowflakeIdGenerator;
import com.singulo.agentmanager.server.dao.RagFileDao;
import com.singulo.agentmanager.server.dao.RagKbDao;
import com.singulo.agentmanager.server.dto.RagFileQuery;
import com.singulo.agentmanager.server.dto.response.RagCapacityResponse;
import com.singulo.agentmanager.server.dto.response.RagFileResponse;
import com.singulo.agentmanager.server.entity.RagCapacity;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;
import com.singulo.agentmanager.server.entity.RagKnowledgeFile;
import com.singulo.agentmanager.server.service.MilvusService;
import com.singulo.agentmanager.server.service.RagFileService;
import com.singulo.agentmanager.server.service.RagKbService;

/**
 * RAG knowledge file service.
 */
@Service
public class RagFileServiceImpl implements RagFileService {

    private static final Logger logger = LoggerFactory.getLogger(RagFileServiceImpl.class);

    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024L; // 20MB

    private static final List<String> SUPPORTED_TYPES = Arrays.asList(
            "MD", "TXT", "DOC", "DOCX", "PDF", "XLS", "XLSX", "CSV",
            "PPT", "PPTX", "HTML", "HTM", "JSON", "YAML", "XML");

    @Autowired
    private RagFileDao ragFileDao;

    @Autowired
    private RagKbDao ragKbDao;

    @Autowired
    private RagKbService ragKbService;

    @Autowired
    private ManagerSnowflakeIdGenerator idGenerator;

    @Autowired
    private MilvusService milvusService;

    @Autowired(required = false)
    private EmbeddingModel embeddingModel;

    @Override
    public RagKnowledgeFile uploadFile(Long kbId, MultipartFile file, EntityContext context) {
        RagKnowledgeBase kb = ragKbDao.findById(kbId, context);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + kbId);
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("文件大小超过限制（最大20MB）");
        }

        String originalFilename = file.getOriginalFilename();
        String fileType = extractFileType(originalFilename);
        if (!SUPPORTED_TYPES.contains(fileType.toUpperCase())) {
            throw new RuntimeException("不支持的文件类型: " + fileType);
        }

        RagCapacityResponse capacity = ragKbService.getCapacity(context);
        if (capacity.getUsedCapacity() + file.getSize() > capacity.getTotalCapacity()) {
            throw new RuntimeException("容量已用尽，请升级套餐");
        }

        String minioPath = "/rag/" + context.getTenantId() + "/" + kbId + "/" + originalFilename;

        RagKnowledgeFile fileEntity = new RagKnowledgeFile();
        fileEntity.setId(idGenerator.nextId());
        fileEntity.setKbId(kbId);
        fileEntity.setFileName(originalFilename);
        fileEntity.setFileType(fileType.toUpperCase());
        fileEntity.setFileSize(file.getSize());
        fileEntity.setMinioPath(minioPath);
        fileEntity.setParseStatus(1);
        fileEntity.setVectorStatus(1);
        fileEntity.setVectorCount(0);
        ragFileDao.insert(fileEntity, context);

        kb.setFileCount(kb.getFileCount() != null ? kb.getFileCount() + 1 : 1);
        kb.setTotalSize(kb.getTotalSize() != null ? kb.getTotalSize() + file.getSize() : file.getSize());
        ragKbDao.update(kb, context);

        String ownerType = resolveOwnerType(context);
        Long ownerId = resolveOwnerId(ownerType, context);
        ragKbDao.updateUsedCapacity(ownerType, ownerId, file.getSize(), context);

        String collectionName = ensureCollectionName(kb, context);
        if (!StringUtils.hasText(collectionName)) {
            markFileAsFailed(fileEntity, "知识库collectionName为空，无法向量化", context);
            logger.error("KB collectionName is empty, skip vectorization: fileId={}, kbId={}", fileEntity.getId(), kbId);
            return fileEntity;
        }

        if (embeddingModel == null) {
            markFileAsFailed(fileEntity, "EmbeddingModel未配置，无法向量化", context);
            logger.error("EmbeddingModel is not configured, skip vectorization: fileId={}, kbId={}", fileEntity.getId(), kbId);
            return fileEntity;
        }

        try {
            Integer dimension = kb.getEmbeddingDimension() != null ? kb.getEmbeddingDimension() : 1024;
            String indexType = kb.getIndexType() != null ? kb.getIndexType() : "IVF_FLAT";
            String metricType = kb.getMetricType() != null ? kb.getMetricType() : "COSINE";

            Map<String, Object> collResult = milvusService.createCollection(
                    collectionName,
                    dimension,
                    indexType,
                    metricType,
                    "Knowledge base: " + kb.getName());
            Object statusObj = collResult != null ? collResult.get("status") : null;
            String status = statusObj != null ? statusObj.toString() : null;
            if (status != null && !"created".equals(status) && !"already_exists".equals(status)) {
                String error = collResult != null && collResult.get("error") != null
                        ? collResult.get("error").toString()
                        : "未知错误";
                markFileAsFailed(fileEntity, "Milvus Collection不可用: " + error, context);
                logger.error("Milvus collection unavailable: collection={}, status={}, error={}", collectionName, status, error);
                return fileEntity;
            }

            byte[] rawBytes = file.getBytes();
            String fileContent = extractTextContent(fileType, rawBytes);
            List<String> chunks = chunkText(fileContent, 800);
            if (chunks.isEmpty()) {
                fileEntity.setVectorCount(0);
                fileEntity.setParseStatus(2);
                fileEntity.setVectorStatus(2);
                fileEntity.setParseError(null);
                fileEntity.setVectorError(null);
                ragFileDao.update(fileEntity, context);
                logger.info("Empty content/chunks, mark parsed with 0 vectors: fileId={}, kbId={}", fileEntity.getId(), kbId);
                return fileEntity;
            }

            EmbeddingResponse embeddingResponse = embeddingModel.embedForResponse(chunks);
            List<org.springframework.ai.embedding.Embedding> embeddingList =
                    embeddingResponse != null ? embeddingResponse.getResults() : null;
            if (embeddingList == null || embeddingList.size() < chunks.size()) {
                markFileAsFailed(fileEntity, "Embedding结果为空或数量不匹配", context);
                logger.error("Invalid embedding result: fileId={}, kbId={}, chunkCount={}, embeddingCount={}",
                        fileEntity.getId(), kbId, chunks.size(), embeddingList == null ? 0 : embeddingList.size());
                return fileEntity;
            }

            int addedCount = 0;
            for (int i = 0; i < chunks.size(); i++) {
                float[] embeddingValues = embeddingList.get(i).getOutput();
                if (embeddingValues == null || embeddingValues.length == 0) {
                    continue;
                }

                List<Float> floatEmbedding = new ArrayList<>();
                for (float value : embeddingValues) {
                    floatEmbedding.add(value);
                }

                MilvusService.DocumentInfo docInfo = new MilvusService.DocumentInfo(
                        chunks.get(i),
                        fileEntity.getId(),
                        kbId,
                        floatEmbedding);

                List<MilvusService.DocumentInfo> singleDoc = new ArrayList<>();
                singleDoc.add(docInfo);
                Map<String, Object> addResult = milvusService.addDocuments(collectionName, singleDoc);
                if (addResult != null && addResult.get("error") != null) {
                    throw new RuntimeException("Milvus写入失败: " + addResult.get("error"));
                }
                addedCount++;
            }

            fileEntity.setVectorCount(addedCount);
            fileEntity.setParseStatus(2);
            fileEntity.setVectorStatus(2);
            fileEntity.setParseError(null);
            fileEntity.setVectorError(null);
            ragFileDao.update(fileEntity, context);

            if (addedCount > 0) {
                kb.setVectorCount(kb.getVectorCount() != null ? kb.getVectorCount() + addedCount : addedCount);
                ragKbDao.update(kb, context);
            }

            logger.info("Vectorization done: fileId={}, kbId={}, vectors={}", fileEntity.getId(), kbId, addedCount);
        } catch (Exception e) {
            logger.error("Vectorization failed: fileId={}, kbId={}, error={}", fileEntity.getId(), kbId, e.getMessage(), e);
            markFileAsFailed(fileEntity, e.getMessage(), context);
        }

        return fileEntity;
    }

    private List<String> chunkText(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return chunks;
        }

        String[] paragraphs = text.split("\n\n|\r\n\r\n");
        StringBuilder currentChunk = new StringBuilder();

        for (String para : paragraphs) {
            if (currentChunk.length() + para.length() > chunkSize) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk = new StringBuilder();
                }

                if (para.length() > chunkSize) {
                    String[] sentences = para.split("[。.!?\n]");
                    for (String sentence : sentences) {
                        if (currentChunk.length() + sentence.length() > chunkSize) {
                            if (currentChunk.length() > 0) {
                                chunks.add(currentChunk.toString().trim());
                                currentChunk = new StringBuilder();
                            }
                        }
                        if (!sentence.trim().isEmpty()) {
                            currentChunk.append(sentence).append(" ");
                        }
                    }
                } else {
                    currentChunk.append(para).append("\n\n");
                }
            } else {
                currentChunk.append(para).append("\n\n");
            }
        }

        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }

    @Override
    public boolean deleteFile(Long id, EntityContext context) {
        RagKnowledgeFile file = ragFileDao.findById(id, context);
        if (file == null) {
            throw new RuntimeException("文件不存在: " + id);
        }

        RagKnowledgeBase kb = ragKbDao.findById(file.getKbId(), context);

        int rows = ragFileDao.deleteById(id, context);

        if (kb != null) {
            kb.setFileCount(kb.getFileCount() != null && kb.getFileCount() > 0 ? kb.getFileCount() - 1 : 0);
            kb.setTotalSize(kb.getTotalSize() != null && kb.getTotalSize() > file.getFileSize()
                    ? kb.getTotalSize() - file.getFileSize()
                    : 0L);
            kb.setVectorCount(kb.getVectorCount() != null && kb.getVectorCount() > file.getVectorCount()
                    ? kb.getVectorCount() - file.getVectorCount()
                    : 0);
            ragKbDao.update(kb, context);
        }

        if (file.getFileSize() != null && file.getFileSize() > 0) {
            String ownerType = resolveOwnerType(context);
            Long ownerId = resolveOwnerId(ownerType, context);
            ragKbDao.updateUsedCapacity(ownerType, ownerId, -file.getFileSize(), context);
        }

        if (kb != null && StringUtils.hasText(kb.getCollectionName())) {
            try {
                List<String> fileIds = new ArrayList<>();
                fileIds.add(String.valueOf(file.getId()));
                milvusService.deleteDocuments(kb.getCollectionName(), fileIds);
                logger.info("Delete vectors done: collection={}, fileId={}", kb.getCollectionName(), file.getId());
            } catch (Exception e) {
                logger.error("Delete vectors failed: collection={}, fileId={}", kb.getCollectionName(), file.getId(), e);
            }
        }

        logger.info("Delete file done: fileId={}, kbId={}", id, file.getKbId());
        return rows > 0;
    }

    @Override
    public List<RagFileResponse> listFiles(Long kbId, EntityContext context) {
        RagFileQuery query = new RagFileQuery();
        query.setKbId(kbId);
        query.setPage(1);
        query.setSize(1000);

        List<RagKnowledgeFile> files = ragFileDao.findByQuery(query, context);
        List<RagFileResponse> responses = new ArrayList<>();
        for (RagKnowledgeFile file : files) {
            RagFileResponse resp = new RagFileResponse();
            resp.setId(file.getId());
            resp.setFileName(file.getFileName());
            resp.setFileType(file.getFileType());
            resp.setFileSize(file.getFileSize());
            resp.setParseStatus(file.getParseStatus());
            resp.setParseError(file.getParseError());
            resp.setVectorCount(file.getVectorCount());
            resp.setCreateTime(file.getCreateTime());
            responses.add(resp);
        }
        return responses;
    }

    @Override
    public boolean reparseFile(Long id, EntityContext context) {
        RagKnowledgeFile file = ragFileDao.findById(id, context);
        if (file == null) {
            throw new RuntimeException("文件不存在: " + id);
        }

        file.setParseStatus(1);
        file.setParseError(null);
        file.setVectorStatus(1);
        file.setVectorError(null);
        file.setVectorCount(0);

        int rows = ragFileDao.update(file, context);
        logger.info("Trigger reparse: fileId={}", id);
        return rows > 0;
    }

    private String ensureCollectionName(RagKnowledgeBase kb, EntityContext context) {
        if (kb == null) {
            return null;
        }

        if (StringUtils.hasText(kb.getCollectionName())) {
            return kb.getCollectionName().trim();
        }

        String collectionName;
        if (kb.getIsGlobal() != null && kb.getIsGlobal() == 1) {
            collectionName = "rag_global_" + kb.getId();
        } else if (context.getTenantId() != null && context.getTenantId() > 0) {
            collectionName = "rag_tenant_" + context.getTenantId() + "_" + kb.getId();
        } else {
            collectionName = "rag_user_" + context.getUserId() + "_" + kb.getId();
        }

        kb.setCollectionName(collectionName);
        if (kb.getEmbeddingDimension() == null) {
            kb.setEmbeddingDimension(1024);
        }
        if (!StringUtils.hasText(kb.getIndexType())) {
            kb.setIndexType("IVF_FLAT");
        }
        if (!StringUtils.hasText(kb.getMetricType())) {
            kb.setMetricType("COSINE");
        }

        ragKbDao.update(kb, context);
        logger.warn("Auto repaired KB collectionName: kbId={}, collectionName={}", kb.getId(), collectionName);
        return collectionName;
    }

    private void markFileAsFailed(RagKnowledgeFile fileEntity, String error, EntityContext context) {
        fileEntity.setParseStatus(3);
        fileEntity.setVectorStatus(3);
        fileEntity.setParseError(error);
        fileEntity.setVectorError(error);
        ragFileDao.update(fileEntity, context);
    }

    private String extractTextContent(String fileType, byte[] bytes) throws Exception {
        switch (fileType.toUpperCase()) {
            case "PDF":
                return extractPdf(bytes);
            case "DOCX":
                return extractDocx(bytes);
            case "DOC":
                return extractDoc(bytes);
            case "XLSX":
                return extractXlsx(bytes);
            case "XLS":
                return extractXls(bytes);
            case "PPTX":
                return extractPptx(bytes);
            case "PPT":
                return extractPpt(bytes);
            case "HTML":
            case "HTM":
                return extractHtml(bytes);
            default:
                return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private String extractPdf(byte[] bytes) throws Exception {
        try (PDDocument doc = Loader.loadPDF(bytes)) {
            return new PDFTextStripper().getText(doc);
        }
    }

    private String extractDocx(byte[] bytes) throws Exception {
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph p : doc.getParagraphs()) {
                sb.append(p.getText()).append("\n");
            }
            return sb.toString();
        }
    }

    private String extractDoc(byte[] bytes) throws Exception {
        try (HWPFDocument doc = new HWPFDocument(new ByteArrayInputStream(bytes))) {
            return doc.getDocumentText();
        }
    }

    private String extractXlsx(byte[] bytes) throws Exception {
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            return workbookToText(wb);
        }
    }

    private String extractXls(byte[] bytes) throws Exception {
        try (Workbook wb = new HSSFWorkbook(new ByteArrayInputStream(bytes))) {
            return workbookToText(wb);
        }
    }

    private String workbookToText(Workbook wb) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
            Sheet sheet = wb.getSheetAt(i);
            for (Row row : sheet) {
                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.STRING) {
                        sb.append(cell.getStringCellValue()).append("\t");
                    } else if (cell.getCellType() == CellType.NUMERIC) {
                        sb.append(cell.getNumericCellValue()).append("\t");
                    }
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private String extractPptx(byte[] bytes) throws Exception {
        try (XMLSlideShow ppt = new XMLSlideShow(new ByteArrayInputStream(bytes))) {
            StringBuilder sb = new StringBuilder();
            for (var slide : ppt.getSlides()) {
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape) {
                        sb.append(((XSLFTextShape) shape).getText()).append("\n");
                    }
                }
            }
            return sb.toString();
        }
    }

    @SuppressWarnings("unchecked")
    private String extractPpt(byte[] bytes) throws Exception {
        try (HSLFSlideShow ppt = new HSLFSlideShow(new ByteArrayInputStream(bytes))) {
            StringBuilder sb = new StringBuilder();
            for (Slide<?, ?> slide : ppt.getSlides()) {
                for (Shape<?, ?> shape : slide.getShapes()) {
                    if (shape instanceof HSLFTextShape) {
                        sb.append(((HSLFTextShape) shape).getText()).append("\n");
                    }
                }
            }
            return sb.toString();
        }
    }

    private String extractHtml(byte[] bytes) {
        return Jsoup.parse(new String(bytes, StandardCharsets.UTF_8)).text();
    }

    private String extractFileType(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "UNKNOWN";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    private String resolveOwnerType(EntityContext context) {
        RagCapacity tenantCapacity = ragKbDao.findCapacity("tenant", context.getTenantId(), context);
        return tenantCapacity != null ? "tenant" : "user";
    }

    private Long resolveOwnerId(String ownerType, EntityContext context) {
        return "tenant".equals(ownerType) ? context.getTenantId() : context.getUserId();
    }
}
