package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.component.MilvusClient;
import com.ruoyi.system.domain.RagCapacity;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.RagKnowledgeFile;
import com.ruoyi.system.domain.dto.RagKbCreateRequest;
import com.ruoyi.system.domain.dto.RagMcpSearchRequest;
import com.ruoyi.system.domain.vo.RagCapacityVO;
import com.ruoyi.system.domain.vo.RagMcpSearchItemVO;
import com.ruoyi.system.domain.vo.RagMcpSearchResponse;
import com.ruoyi.system.domain.vo.SearchResultVO;
import com.ruoyi.system.mapper.ProjectKnowledgeBaseMountMapper;
import com.ruoyi.system.mapper.RagCapacityMapper;
import com.ruoyi.system.mapper.RagKnowledgeBaseMapper;
import com.ruoyi.system.mapper.RagKnowledgeFileMapper;
import com.ruoyi.system.service.IRagKnowledgeService;

/**
 * RAG知识库服务实现
 */
@Service
public class RagKnowledgeServiceImpl implements IRagKnowledgeService
{
    private static final Logger log = LoggerFactory.getLogger(RagKnowledgeServiceImpl.class);

    private static final long DEFAULT_TOTAL_CAPACITY = 5368709120L;
    private static final int MCP_RAG_MAX_FILE_IDS = 5;
    private static final String ATTR_GLOBAL = "global";
    private static final String ATTR_PROJECT = "project";
    private static final String ATTR_PERSONAL = "personal";

    @Autowired
    private RagKnowledgeBaseMapper kbMapper;

    @Autowired
    private RagKnowledgeFileMapper fileMapper;

    @Autowired
    private RagCapacityMapper capacityMapper;

    @Autowired
    private ProjectKnowledgeBaseMountMapper mountMapper;

    @Autowired
    private MilvusClient milvusClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createKnowledgeBase(RagKbCreateRequest request, Long userId)
    {
        if (request == null || !StringUtils.hasText(request.getName()))
        {
            throw new ServiceException("知识库名称不能为空");
        }
        String attr = normalizeAttr(request.getAttr());
        if (ATTR_GLOBAL.equals(attr) && !SecurityUtils.isAdmin(userId))
        {
            throw new ServiceException("全局知识库仅管理员可创建");
        }
        if (kbMapper.countByNameAndUser(request.getName().trim(), userId, null) > 0)
        {
            throw new ServiceException("知识库名称已存在: " + request.getName());
        }
        Long id = generateId();
        String collectionName = generateCollectionName(attr, userId, request.getProjectId(), id);
        RagKnowledgeBase kb = new RagKnowledgeBase();
        kb.setId(id);
        kb.setName(request.getName().trim());
        kb.setDescription(request.getDescription());
        kb.setIcon(StringUtils.hasText(request.getIcon()) ? request.getIcon() : "📚");
        kb.setIconColor(StringUtils.hasText(request.getIconColor()) ? request.getIconColor() : "#8a5fc8");
        kb.setAttr(attr);
        kb.setFileCount(0);
        kb.setTotalSize(0L);
        kb.setVectorCount(0);
        kb.setMountCount(0);
        kb.setCollectionName(collectionName);
        kb.setEmbeddingDimension(1024);
        kb.setIndexType("IVF_FLAT");
        kb.setMetricType("COSINE");
        kb.setProjectId(request.getProjectId());
        kb.setCreateBy(userId);
        kb.setCreateTime(new Date());
        Map<String, Object> collResult = milvusClient.createCollection(collectionName, 1024, "IVF_FLAT", "COSINE",
                "Knowledge base: " + kb.getName());
        Object status = collResult.get("status");
        if ("error".equals(status))
        {
            log.warn("Milvus collection create failed, continue: {}", collResult.get("error"));
        }
        kbMapper.insert(kb);
        ensureCapacityRecord(userId);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateKnowledgeBase(Long id, RagKbCreateRequest request, Long userId)
    {
        RagKnowledgeBase kb = requireKb(id);
        assertCanEditKb(kb, userId);
        if (request.getAttr() != null && !request.getAttr().trim().isEmpty())
        {
            String newAttr = request.getAttr().trim();
            if (ATTR_GLOBAL.equals(newAttr) && !SecurityUtils.isAdmin(userId))
            {
                throw new ServiceException("全局知识库仅管理员可编辑属性");
            }
            if (ATTR_PROJECT.equals(kb.getAttr()) && ATTR_PERSONAL.equals(newAttr)
                    && mountMapper.countByKbId(id) > 0)
            {
                throw new ServiceException("请先解除所有挂载关系");
            }
            kb.setAttr(newAttr);
        }
        if (StringUtils.hasText(request.getName()))
        {
            if (kbMapper.countByNameAndUser(request.getName().trim(), userId, id) > 0)
            {
                throw new ServiceException("知识库名称已存在");
            }
            kb.setName(request.getName().trim());
        }
        if (request.getDescription() != null)
        {
            kb.setDescription(request.getDescription());
        }
        if (request.getIcon() != null)
        {
            kb.setIcon(request.getIcon());
        }
        if (request.getIconColor() != null)
        {
            kb.setIconColor(request.getIconColor());
        }
        kb.setUpdateBy(userId);
        kbMapper.update(kb);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteKnowledgeBase(Long id, Long userId)
    {
        RagKnowledgeBase kb = requireKb(id);
        assertCanEditKb(kb, userId);
        if (mountMapper.countByKbId(id) > 0)
        {
            throw new ServiceException("请先解除所有挂载关系");
        }
        fileMapper.softDeleteByKbId(id, userId);
        kbMapper.softDelete(id, userId);
        if (kb.getTotalSize() != null && kb.getTotalSize() > 0)
        {
            capacityMapper.updateUsedCapacity("user", userId, -kb.getTotalSize());
        }
        if (StringUtils.hasText(kb.getCollectionName()))
        {
            milvusClient.deleteCollection(kb.getCollectionName());
        }
    }

    @Override
    public RagKnowledgeBase getKnowledgeBase(Long id)
    {
        RagKnowledgeBase kb = requireKb(id);
        kb.setMountedCount(mountMapper.countByKbId(id));
        return kb;
    }

    @Override
    public List<RagKnowledgeBase> listKnowledgeBases(Long userId, String attr)
    {
        List<RagKnowledgeBase> list = kbMapper.selectList(userId, attr);
        for (RagKnowledgeBase kb : list)
        {
            kb.setMountedCount(mountMapper.countByKbId(kb.getId()));
        }
        return list;
    }

    @Override
    public RagCapacityVO getCapacity(Long userId)
    {
        RagCapacityVO vo = new RagCapacityVO();
        RagCapacity capacity = capacityMapper.selectByOwner("user", userId);
        if (capacity != null)
        {
            vo.setTotalCapacity(capacity.getTotalCapacity());
            vo.setUsedCapacity(capacity.getUsedCapacity());
        }
        else
        {
            vo.setTotalCapacity(DEFAULT_TOTAL_CAPACITY);
            vo.setUsedCapacity(0L);
        }
        if (vo.getTotalCapacity() != null && vo.getTotalCapacity() > 0)
        {
            vo.setUsedPercent((int) (vo.getUsedCapacity() * 100 / vo.getTotalCapacity()));
        }
        else
        {
            vo.setUsedPercent(0);
        }
        return vo;
    }

    @Override
    public List<SearchResultVO> search(Long kbId, String query, int topK, Double threshold)
    {
        if (!StringUtils.hasText(query))
        {
            return Collections.emptyList();
        }
        RagKnowledgeBase kb = requireKb(kbId);
        if (!StringUtils.hasText(kb.getCollectionName()))
        {
            return Collections.emptyList();
        }
        double th = threshold != null ? threshold : 0.35d;
        Map<String, Object> searchResult = milvusClient.searchDocuments(
                kb.getCollectionName(), query, topK > 0 ? topK : 5, th, null);
        return mapSearchResults(searchResult, kbId);
    }

    @Override
    public List<SearchResultVO> searchByProjectMount(Long projectId, String query, int limit)
    {
        if (projectId == null || !StringUtils.hasText(query))
        {
            return Collections.emptyList();
        }
        List<Long> kbIds = mountMapper.selectKbIdsByProjectId(projectId);
        if (kbIds.isEmpty())
        {
            return Collections.emptyList();
        }
        int topK = limit > 0 ? limit : 5;
        Map<String, SearchResultVO> bestByFile = new HashMap<>();
        for (Long kbId : kbIds)
        {
            RagKnowledgeBase kb = kbMapper.selectById(kbId);
            if (kb == null || !StringUtils.hasText(kb.getCollectionName()))
            {
                continue;
            }
            Map<String, Object> searchResult = milvusClient.searchDocuments(
                    kb.getCollectionName(), query, topK, 0.35d, null);
            List<SearchResultVO> hits = mapSearchResults(searchResult, kbId);
            for (SearchResultVO hit : hits)
            {
                SearchResultVO cur = bestByFile.get(hit.getFileId());
                if (cur == null || (hit.getScore() != null && (cur.getScore() == null || hit.getScore() > cur.getScore())))
                {
                    bestByFile.put(hit.getFileId(), hit);
                }
            }
        }
        List<SearchResultVO> results = new ArrayList<>(bestByFile.values());
        results.sort(Comparator.comparing(SearchResultVO::getScore,
                Comparator.nullsLast(Comparator.reverseOrder())));
        if (results.size() > topK)
        {
            return new ArrayList<>(results.subList(0, topK));
        }
        return results;
    }

    @Override
    public RagMcpSearchResponse mcpSearch(RagMcpSearchRequest request, Long defaultProjectId)
    {
        List<String> keywords = normalizeMcpKeywords(request);
        if (keywords.isEmpty())
        {
            throw new ServiceException("必须提供 keywords 或 query，至少一个关键词");
        }
        boolean broad = request.getMode() != null && "broad".equalsIgnoreCase(request.getMode().trim());
        int topKPerKb = broad ? 8 : 4;
        double threshold = broad ? 0.35d : 0.55d;
        List<Long> kbIds = resolveMcpKbIds(request, defaultProjectId);
        RagMcpSearchResponse empty = new RagMcpSearchResponse();
        empty.setFileIds(Collections.emptyList());
        empty.setItems(Collections.emptyList());
        if (kbIds.isEmpty())
        {
            return empty;
        }
        Map<String, McpScoreAgg> bestByFile = new HashMap<>();
        List<String> warnings = new ArrayList<>();
        for (Long kbId : kbIds)
        {
            RagKnowledgeBase kb = kbMapper.selectById(kbId);
            if (kb == null || !StringUtils.hasText(kb.getCollectionName()))
            {
                warnings.add("知识库不存在或缺少 collection: kbId=" + kbId);
                continue;
            }
            for (String kw : keywords)
            {
                try
                {
                    Map<String, Object> searchResult = milvusClient.searchDocuments(
                            kb.getCollectionName(), kw, topKPerKb, threshold, null);
                    Object err = searchResult.get("error");
                    if (err != null)
                    {
                        warnings.add("Milvus kbId=" + kbId + " keyword=[" + kw + "]: " + err);
                    }
                    mergeMcpHits(bestByFile, searchResult, kbId);
                }
                catch (Exception e)
                {
                    log.warn("MCP RAG search failed kbId={}, keyword={}", kbId, kw, e);
                    warnings.add("检索异常 kbId=" + kbId + ": " + e.getMessage());
                }
            }
        }
        List<RagMcpSearchItemVO> items = new ArrayList<>();
        for (Map.Entry<String, McpScoreAgg> e : bestByFile.entrySet())
        {
            RagMcpSearchItemVO row = new RagMcpSearchItemVO();
            row.setFileId(e.getKey());
            row.setKbId(String.valueOf(e.getValue().kbId));
            row.setScore(e.getValue().score);
            row.setSnippet(truncate(e.getValue().content, 300));
            items.add(row);
        }
        items.sort(Comparator.comparing(RagMcpSearchItemVO::getScore,
                Comparator.nullsLast(Comparator.reverseOrder())));
        if (items.size() > MCP_RAG_MAX_FILE_IDS)
        {
            items = new ArrayList<>(items.subList(0, MCP_RAG_MAX_FILE_IDS));
        }
        List<String> fileIds = new ArrayList<>();
        for (RagMcpSearchItemVO item : items)
        {
            fileIds.add(item.getFileId());
        }
        RagMcpSearchResponse response = new RagMcpSearchResponse();
        response.setFileIds(fileIds);
        response.setItems(items);
        if (!warnings.isEmpty())
        {
            response.setWarning(String.join("; ", warnings));
        }
        return response;
    }

    @SuppressWarnings("unchecked")
    private List<SearchResultVO> mapSearchResults(Map<String, Object> searchResult, Long kbId)
    {
        List<SearchResultVO> results = new ArrayList<>();
        Object resultsObj = searchResult.get("results");
        if (!(resultsObj instanceof List))
        {
            return results;
        }
        for (Object obj : (List<?>) resultsObj)
        {
            if (!(obj instanceof Map))
            {
                continue;
            }
            Map<String, Object> item = (Map<String, Object>) obj;
            String content = item.get("content") != null ? String.valueOf(item.get("content")) : null;
            if (!StringUtils.hasText(content))
            {
                continue;
            }
            SearchResultVO vo = new SearchResultVO();
            vo.setFileId(item.get("fileId") != null ? String.valueOf(item.get("fileId")) : null);
            vo.setKbId(kbId != null ? String.valueOf(kbId) : null);
            vo.setContent(content);
            vo.setSnippet(truncate(content, 500));
            Object scoreObj = item.get("score");
            if (scoreObj instanceof Number)
            {
                vo.setScore(((Number) scoreObj).doubleValue());
            }
            if (vo.getFileId() != null)
            {
                try
                {
                    RagKnowledgeFile file = fileMapper.selectById(Long.parseLong(vo.getFileId()));
                    if (file != null)
                    {
                        vo.setFileName(file.getFileName());
                    }
                }
                catch (NumberFormatException ignored)
                {
                }
            }
            results.add(vo);
        }
        return results;
    }

    @SuppressWarnings("unchecked")
    private void mergeMcpHits(Map<String, McpScoreAgg> bestByFile, Map<String, Object> searchResult, Long kbId)
    {
        Object resultsObj = searchResult.get("results");
        if (!(resultsObj instanceof List))
        {
            return;
        }
        for (Object obj : (List<?>) resultsObj)
        {
            if (!(obj instanceof Map))
            {
                continue;
            }
            Map<String, Object> item = (Map<String, Object>) obj;
            String fileId = item.get("fileId") != null ? String.valueOf(item.get("fileId")) : null;
            if (!StringUtils.hasText(fileId))
            {
                continue;
            }
            Double score = toDouble(item.get("score"));
            String content = item.get("content") != null ? String.valueOf(item.get("content")) : null;
            McpScoreAgg cur = bestByFile.get(fileId);
            if (cur == null)
            {
                McpScoreAgg n = new McpScoreAgg();
                n.kbId = kbId;
                n.score = score;
                n.content = content;
                bestByFile.put(fileId, n);
            }
            else if (score != null && (cur.score == null || score > cur.score))
            {
                cur.score = score;
                cur.kbId = kbId;
                cur.content = content;
            }
        }
    }

    private List<Long> resolveMcpKbIds(RagMcpSearchRequest request, Long defaultProjectId)
    {
        List<String> rawIds = request.getKbIds();
        if (rawIds != null && !rawIds.isEmpty())
        {
            List<Long> out = new ArrayList<>();
            for (String s : rawIds)
            {
                if (!StringUtils.hasText(s))
                {
                    continue;
                }
                out.add(Long.parseLong(s.trim()));
            }
            return out;
        }
        Long projectId = defaultProjectId;
        if (StringUtils.hasText(request.getProjectId()))
        {
            projectId = Long.parseLong(request.getProjectId().trim());
        }
        if (projectId == null)
        {
            throw new ServiceException("未指定 kb_ids 且缺少 project_id，无法限定检索范围");
        }
        return mountMapper.selectKbIdsByProjectId(projectId);
    }

    private static List<String> normalizeMcpKeywords(RagMcpSearchRequest request)
    {
        List<String> raw = new ArrayList<>();
        if (StringUtils.hasText(request.getQuery()))
        {
            raw.add(request.getQuery());
        }
        if (request.getKeywords() != null)
        {
            raw.addAll(request.getKeywords());
        }
        List<String> out = new ArrayList<>();
        for (String s : raw)
        {
            if (s == null)
            {
                continue;
            }
            for (String part : s.split("[\\s,，;；、]+"))
            {
                String t = part.trim();
                if (!t.isEmpty())
                {
                    out.add(t);
                }
            }
        }
        return out;
    }

    private RagKnowledgeBase requireKb(Long id)
    {
        RagKnowledgeBase kb = kbMapper.selectById(id);
        if (kb == null)
        {
            throw new ServiceException("知识库不存在: " + id);
        }
        return kb;
    }

    @Override
    public void assertCanEditKb(Long kbId, Long userId)
    {
        assertCanEditKb(requireKb(kbId), userId);
    }

    private void assertCanEditKb(RagKnowledgeBase kb, Long userId)
    {
        if (ATTR_GLOBAL.equals(kb.getAttr()))
        {
            if (!SecurityUtils.isAdmin(userId))
            {
                throw new ServiceException("无权操作全局知识库");
            }
        }
        else if (!userId.equals(kb.getCreateBy()))
        {
            throw new ServiceException("无权操作他人的知识库");
        }
    }

    private void ensureCapacityRecord(Long userId)
    {
        RagCapacity capacity = capacityMapper.selectByOwner("user", userId);
        if (capacity == null)
        {
            RagCapacity newCap = new RagCapacity();
            newCap.setId(generateId());
            newCap.setOwnerType("user");
            newCap.setOwnerId(userId);
            newCap.setTotalCapacity(DEFAULT_TOTAL_CAPACITY);
            newCap.setUsedCapacity(0L);
            try
            {
                capacityMapper.insert(newCap);
            }
            catch (Exception e)
            {
                log.warn("Init capacity record failed: {}", e.getMessage());
            }
        }
    }

    private static String normalizeAttr(String attr)
    {
        if (StringUtils.hasText(attr))
        {
            return attr.trim();
        }
        return ATTR_PERSONAL;
    }

    private static String generateCollectionName(String attr, Long userId, Long projectId, Long kbId)
    {
        if (ATTR_GLOBAL.equals(attr))
        {
            return "rag_global_" + kbId;
        }
        if (ATTR_PROJECT.equals(attr))
        {
            return "rag_project_" + (projectId != null ? projectId : 0) + "_" + kbId;
        }
        return "rag_user_" + userId + "_" + kbId;
    }

    private static String truncate(String text, int maxLen)
    {
        if (text == null || text.length() <= maxLen)
        {
            return text;
        }
        return text.substring(0, maxLen) + "...";
    }

    private static Double toDouble(Object o)
    {
        if (o instanceof Number)
        {
            return ((Number) o).doubleValue();
        }
        return null;
    }

    private Long generateId()
    {
        long epochBase = 1577836800L;
        long timePart = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart = (long) (Math.random() * 65536);
        return timePart | randPart;
    }

    private static final class McpScoreAgg
    {
        private Long kbId;
        private Double score;
        private String content;
    }
}
