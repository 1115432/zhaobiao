package com.singulo.agentmanager.server.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.common.context.UserContextHolder;
import com.singulo.agentmanager.common.util.ManagerSnowflakeIdGenerator;
import com.singulo.agentmanager.server.dao.ProjectKbMountDao;
import com.singulo.agentmanager.server.dao.RagFileDao;
import com.singulo.agentmanager.server.dao.RagKbDao;
import com.singulo.agentmanager.server.dto.ProjectKbMountQuery;
import com.singulo.agentmanager.server.dto.RagKbListQuery;
import com.singulo.agentmanager.server.dto.request.RagKbRequest;
import com.singulo.agentmanager.server.dto.request.RagMcpSearchRequest;
import com.singulo.agentmanager.server.dto.response.RagCapacityResponse;
import com.singulo.agentmanager.server.dto.response.RagMcpSearchItem;
import com.singulo.agentmanager.server.dto.response.RagMcpSearchResponse;
import com.singulo.agentmanager.server.entity.ProjectKbMount;
import com.singulo.agentmanager.server.entity.RagCapacity;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;
import com.singulo.agentmanager.server.service.MilvusService;
import com.singulo.agentmanager.server.service.RagKbService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * RAG知识库业务逻辑实现
 */
@Service
public class RagKbServiceImpl implements RagKbService {

    private static final Logger logger = LoggerFactory.getLogger(RagKbServiceImpl.class);

    private static final long DEFAULT_TOTAL_CAPACITY = 104857600L;

    /** MCP get_file_by_rag：按最高分排序后最多返回的 file_id 条数 */
    private static final int MCP_RAG_MAX_FILE_IDS = 5;

    private static final String ATTR_GLOBAL = "global";
    private static final String ATTR_PROJECT = "project";
    private static final String ATTR_PERSONAL = "personal";

    @Autowired
    private RagKbDao ragKbDao;

    @Autowired
    private RagFileDao ragFileDao;

    @Autowired
    private ManagerSnowflakeIdGenerator idGenerator;

    @Autowired
    private MilvusService milvusService;

    @Autowired
    private ProjectKbMountDao projectKbMountDao;

    @Override
    public Long createKb(RagKbRequest request, EntityContext context) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new RuntimeException("知识库名称不能为空");
        }

        String attr = normalizeAttr(request);
        if (ATTR_GLOBAL.equals(attr) && !isSystemAdmin()) {
            throw new RuntimeException("全局知识库仅管理员可创建");
        }

        List<RagKnowledgeBase> existing = ragKbDao.findByUserAndTenant(context);
        for (RagKnowledgeBase kb : existing) {
            if (kb.getCreateUser() != null && kb.getCreateUser().equals(context.getUserId())
                && request.getName().trim().equals(kb.getName())) {
                throw new RuntimeException("知识库名称已存在: " + request.getName());
            }
        }

        RagKnowledgeBase entity = new RagKnowledgeBase();
        entity.setId(idGenerator.nextId());
        entity.setName(request.getName().trim());
        entity.setDescription(request.getDescription());
        entity.setIcon(request.getIcon());
        entity.setIconColor(request.getIconColor());
        entity.setFileCount(0);
        entity.setTotalSize(0L);
        entity.setVectorCount(0);
        entity.setAttr(attr);
        entity.setIsGlobal(ATTR_GLOBAL.equals(attr) ? 1 : 0);
        String collectionName = generateCollectionName(request, context, entity.getId());
        entity.setCollectionName(collectionName);
        entity.setEmbeddingDimension(1024);
        entity.setIndexType("IVF_FLAT");
        entity.setMetricType("COSINE");

        try {
            milvusService.createCollection(collectionName, 1024, "IVF_FLAT", "COSINE",
                    "Knowledge base: " + request.getName());
        } catch (Exception e) {
            logger.error("创建Milvus Collection失败: {}", collectionName, e);
            throw new RuntimeException("创建知识库失败: " + e.getMessage());
        }

        ragKbDao.insert(entity, context);
        ensureCapacityRecord(context);

        logger.info("创建知识库成功, id={}, name={}, collection={}", entity.getId(), entity.getName(), collectionName);
        return entity.getId();
    }

    @Override
    public boolean updateKb(Long id, RagKbRequest request, EntityContext context) {
        RagKnowledgeBase kb = ragKbDao.findById(id, context);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + id);
        }
        assertCanEditKb(kb, context);

        String oldAttr = effectiveAttr(kb);
        if (request.getAttr() != null && !request.getAttr().trim().isEmpty()) {
            String newAttr = request.getAttr().trim();
            if (ATTR_GLOBAL.equals(newAttr) && !isSystemAdmin()) {
                throw new RuntimeException("全局知识库仅管理员可编辑属性");
            }
            if (ATTR_PROJECT.equals(oldAttr) && ATTR_PERSONAL.equals(newAttr)) {
                ProjectKbMountQuery mq = new ProjectKbMountQuery();
                mq.setKbId(id);
                if (projectKbMountDao.countByQuery(mq, context) > 0) {
                    throw new RuntimeException("请先解除所有挂载关系");
                }
            }
            kb.setAttr(newAttr);
            kb.setIsGlobal(ATTR_GLOBAL.equals(newAttr) ? 1 : 0);
        }

        if (request.getName() != null) {
            kb.setName(request.getName().trim());
        }
        if (request.getDescription() != null) {
            kb.setDescription(request.getDescription());
        }
        if (request.getIcon() != null) {
            kb.setIcon(request.getIcon());
        }
        if (request.getIconColor() != null) {
            kb.setIconColor(request.getIconColor());
        }

        int rows = ragKbDao.update(kb, context);
        logger.info("更新知识库成功, id={}, name={}", id, kb.getName());
        return rows > 0;
    }

    @Override
    public boolean deleteKb(Long id, EntityContext context) {
        RagKnowledgeBase kb = ragKbDao.findById(id, context);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + id);
        }
        assertCanEditKb(kb, context);

        ProjectKbMountQuery mq = new ProjectKbMountQuery();
        mq.setKbId(id);
        if (projectKbMountDao.countByQuery(mq, context) > 0) {
            throw new RuntimeException("请先解除所有挂载关系");
        }

        int fileRows = ragFileDao.batchDeleteByKbId(id, context);
        int rows = ragKbDao.softDelete(id, context);

        if (kb.getTotalSize() != null && kb.getTotalSize() > 0) {
            String ownerType = resolveOwnerType(context);
            Long ownerId = resolveOwnerId(ownerType, context);
            ragKbDao.updateUsedCapacity(ownerType, ownerId, -kb.getTotalSize(), context);
        }

        if (kb.getCollectionName() != null && !kb.getCollectionName().isEmpty()) {
            try {
                milvusService.deleteCollection(kb.getCollectionName());
                logger.info("删除Milvus Collection成功: {}", kb.getCollectionName());
            } catch (Exception e) {
                logger.error("删除Milvus Collection失败: {}", kb.getCollectionName(), e);
            }
        }

        logger.info("删除知识库成功, id={}, 关联文件{}条", id, fileRows);
        return rows > 0;
    }

    @Override
    public RagKnowledgeBase getKbDetail(Long id, EntityContext context) {
        RagKnowledgeBase kb = ragKbDao.findById(id, context);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + id);
        }
        fillMountedCount(kb, context);
        return kb;
    }

    @Override
    public List<RagKnowledgeBase> listByUser(EntityContext context) {
        return listByUser(context, null);
    }

    @Override
    public List<RagKnowledgeBase> listByUser(EntityContext context, String attrFilter) {
        RagKbListQuery q = new RagKbListQuery();
        q.setUserScopeFilter(true);
        if (attrFilter != null && !attrFilter.trim().isEmpty()) {
            q.setAttrEqual(attrFilter.trim());
        }
        List<RagKnowledgeBase> list = ragKbDao.findByQuery(q, context);
        for (RagKnowledgeBase kb : list) {
            fillMountedCount(kb, context);
        }
        return list;
    }

    @Override
    public RagCapacityResponse getCapacity(EntityContext context) {
        RagCapacityResponse response = new RagCapacityResponse();

        RagCapacity tenantCapacity = ragKbDao.findCapacity("tenant", context.getTenantId(), context);
        if (tenantCapacity != null) {
            response.setTotalCapacity(tenantCapacity.getTotalCapacity());
            response.setUsedCapacity(tenantCapacity.getUsedCapacity());
        } else {
            RagCapacity userCapacity = ragKbDao.findCapacity("user", context.getUserId(), context);
            if (userCapacity != null) {
                response.setTotalCapacity(userCapacity.getTotalCapacity());
                response.setUsedCapacity(userCapacity.getUsedCapacity());
            } else {
                response.setTotalCapacity(DEFAULT_TOTAL_CAPACITY);
                response.setUsedCapacity(0L);
            }
        }

        if (response.getTotalCapacity() != null && response.getTotalCapacity() > 0) {
            int percent = (int) (response.getUsedCapacity() * 100 / response.getTotalCapacity());
            response.setUsedPercent(percent);
        } else {
            response.setUsedPercent(0);
        }

        return response;
    }

    @Override
    public Map<String, Object> getVectorStats(Long id, EntityContext context) {
        RagKnowledgeBase kb = ragKbDao.findById(id, context);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + id);
        }
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("kbId", kb.getId());
        stats.put("kbName", kb.getName());
        stats.put("fileCount", kb.getFileCount());
        stats.put("vectorCount", kb.getVectorCount());
        stats.put("totalSize", kb.getTotalSize());
        stats.put("collectionName", kb.getCollectionName());
        return stats;
    }

    @Override
    public RagMcpSearchResponse searchByKeywordsForMcp(RagMcpSearchRequest request, HttpServletRequest httpRequest) {
        EntityContext context = EntityContext.fromRequest(httpRequest);
        List<String> rawKeywords = new ArrayList<>();
        if (request.getQuery() != null && !request.getQuery().trim().isEmpty()) {
            rawKeywords.add(request.getQuery());
        }
        if (request.getKeywords() != null) {
            rawKeywords.addAll(request.getKeywords());
        }
        List<String> keywords = normalizeMcpKeywords(rawKeywords);
        if (keywords.isEmpty()) {
            throw new IllegalArgumentException("必须提供 keywords（字符串数组，或逗号分隔字符串），至少一个关键词");
        }

        String mode = request.getMode();
        boolean broad = mode != null && "broad".equalsIgnoreCase(mode.trim());
        int topKPerKb = broad ? 8 : 4;
        double threshold = broad ? 0.35d : 0.55d;

        List<Long> kbIds = resolveMcpKbIds(request, context);
        RagMcpSearchResponse empty = new RagMcpSearchResponse();
        empty.setFileIds(Collections.emptyList());
        empty.setItems(Collections.emptyList());
        if (kbIds.isEmpty()) {
            return empty;
        }

        Map<String, McpScoreAgg> bestByFile = new HashMap<>();
        List<String> warnings = new ArrayList<>();

        for (Long kbId : kbIds) {
            RagKnowledgeBase kb = ragKbDao.findById(kbId, context);
            if (kb == null || kb.getCollectionName() == null || kb.getCollectionName().trim().isEmpty()) {
                warnings.add("知识库不存在或缺少 collection: kbId=" + kbId);
                continue;
            }
            String collection = kb.getCollectionName().trim();
            for (String kw : keywords) {
                try {
                    Map<String, Object> searchResult = milvusService.searchDocuments(
                            collection, kw, topKPerKb, threshold, null);
                    Object err = searchResult.get("error");
                    if (err != null) {
                        warnings.add("Milvus kbId=" + kbId + " keyword=[" + kw + "]: " + err);
                    }
                    Object resultsObj = searchResult.get("results");
                    if (!(resultsObj instanceof List)) {
                        continue;
                    }
                    List<?> results = (List<?>) resultsObj;
                    for (Object obj : results) {
                        if (!(obj instanceof Map)) {
                            continue;
                        }
                        @SuppressWarnings("unchecked")
                        Map<String, Object> item = (Map<String, Object>) obj;
                        Object fileIdObj = item.get("fileId");
                        if (fileIdObj == null) {
                            continue;
                        }
                        String fileIdStr = String.valueOf(fileIdObj);
                        Double score = mcpToDouble(item.get("score"));
                        String content = item.get("content") != null ? String.valueOf(item.get("content")) : null;
                        mergeMcpBest(bestByFile, fileIdStr, kb.getId(), score, content);
                    }
                } catch (Exception e) {
                    logger.warn("RAG MCP search failed kbId={}, keyword={}", kbId, kw, e);
                    warnings.add("检索异常 kbId=" + kbId + " keyword=[" + kw + "]: " + e.getMessage());
                }
            }
        }

        List<RagMcpSearchItem> items = new ArrayList<>();
        for (Map.Entry<String, McpScoreAgg> e : bestByFile.entrySet()) {
            RagMcpSearchItem row = new RagMcpSearchItem();
            row.setFileId(e.getKey());
            row.setKbId(e.getValue().kbId);
            row.setScore(e.getValue().score);
            row.setSnippet(buildSnippet(e.getValue().content));
            items.add(row);
        }
        items.sort(Comparator.comparing(RagMcpSearchItem::getScore,
                Comparator.nullsLast(Comparator.reverseOrder())));

        if (items.size() > MCP_RAG_MAX_FILE_IDS) {
            items = new ArrayList<>(items.subList(0, MCP_RAG_MAX_FILE_IDS));
        }
        List<String> fileIds = items.stream().map(RagMcpSearchItem::getFileId).collect(Collectors.toList());

        RagMcpSearchResponse response = new RagMcpSearchResponse();
        response.setFileIds(fileIds);
        response.setItems(items);
        if (!warnings.isEmpty()) {
            response.setWarning(String.join("; ", warnings));
        }
        return response;
    }

    private List<Long> resolveMcpKbIds(RagMcpSearchRequest request, EntityContext context) {
        List<String> rawIds = request.getKbIds();
        if (rawIds != null && !rawIds.isEmpty()) {
            List<Long> out = new ArrayList<>();
            for (String s : rawIds) {
                if (s == null || s.trim().isEmpty()) {
                    continue;
                }
                try {
                    out.add(Long.parseLong(s.trim()));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("kb_ids 含非法数字: " + s);
                }
            }
            return out;
        }
        Long projectId = null;
        if (request.getProjectId() != null && !request.getProjectId().trim().isEmpty()) {
            try {
                projectId = Long.parseLong(request.getProjectId().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("project_id 格式非法: " + request.getProjectId());
            }
        }
        if (projectId == null) {
            projectId = UserContextHolder.getCurrentProjectId();
        }
        if (projectId == null) {
            throw new IllegalArgumentException("未指定 kb_ids 且请求头缺少 X-Project-Id，无法限定检索范围");
        }
        ProjectKbMountQuery q = new ProjectKbMountQuery();
        q.setProjectId(projectId);
        List<ProjectKbMount> mounts = projectKbMountDao.findByQuery(q, context);
        List<Long> ids = new ArrayList<>();
        for (ProjectKbMount m : mounts) {
            if (m.getKbId() != null) {
                ids.add(m.getKbId());
            }
        }
        return ids;
    }

    private static List<String> normalizeMcpKeywords(List<String> raw) {
        if (raw == null) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<>();
        for (String s : raw) {
            if (s == null) {
                continue;
            }
            String[] parts = s.split("[\\s,，;；、]+");
            for (String part : parts) {
                String t = part.trim();
                if (!t.isEmpty()) {
                    out.add(t);
                }
            }
        }
        return out;
    }

    private static void mergeMcpBest(Map<String, McpScoreAgg> bestByFile, String fileIdStr, Long kbId, Double score, String content) {
        if (fileIdStr == null || fileIdStr.isEmpty()) {
            return;
        }
        McpScoreAgg cur = bestByFile.get(fileIdStr);
        if (cur == null) {
            McpScoreAgg n = new McpScoreAgg();
            n.kbId = kbId;
            n.score = score;
            n.content = content;
            bestByFile.put(fileIdStr, n);
            return;
        }
        if (score != null && (cur.score == null || score > cur.score)) {
            cur.score = score;
            cur.kbId = kbId;
            cur.content = content;
        }
    }

    private static Double mcpToDouble(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof Number) {
            return ((Number) o).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static final class McpScoreAgg {
        private Long kbId;
        private Double score;
        private String content;
    }

    static String buildSnippet(String content) {
        if (content == null) {
            return null;
        }
        return content.trim();
    }

    private void fillMountedCount(RagKnowledgeBase kb, EntityContext context) {
        ProjectKbMountQuery mq = new ProjectKbMountQuery();
        mq.setKbId(kb.getId());
        kb.setMountedCount((int) projectKbMountDao.countByQuery(mq, context));
    }

    private static String normalizeAttr(RagKbRequest request) {
        if (request.getAttr() != null && !request.getAttr().trim().isEmpty()) {
            return request.getAttr().trim();
        }
        if (request.getIsGlobal() != null && request.getIsGlobal() == 1) {
            return ATTR_GLOBAL;
        }
        return ATTR_PERSONAL;
    }

    private static String effectiveAttr(RagKnowledgeBase kb) {
        if (kb.getAttr() != null && !kb.getAttr().isEmpty()) {
            return kb.getAttr();
        }
        if (kb.getIsGlobal() != null && kb.getIsGlobal() == 1) {
            return ATTR_GLOBAL;
        }
        return ATTR_PERSONAL;
    }

    private static boolean isGlobalKb(RagKnowledgeBase kb) {
        return ATTR_GLOBAL.equals(effectiveAttr(kb));
    }

    private void assertCanEditKb(RagKnowledgeBase kb, EntityContext context) {
        if (isGlobalKb(kb)) {
            if (!isSystemAdmin()) {
                throw new RuntimeException("无权操作全局知识库");
            }
        } else {
            if (!kb.getCreateUser().equals(context.getUserId())) {
                throw new RuntimeException("无权操作他人的知识库");
            }
        }
    }

    private static boolean isSystemAdmin() {
        Short t = UserContextHolder.getCurrentUserType();
        return t != null && t == 0;
    }

    private void ensureCapacityRecord(EntityContext context) {
        String ownerType = resolveOwnerType(context);
        Long ownerId = resolveOwnerId(ownerType, context);
        RagCapacity capacity = ragKbDao.findCapacity(ownerType, ownerId, context);
        if (capacity == null) {
            RagCapacity newCapacity = new RagCapacity();
            newCapacity.setId(idGenerator.nextId());
            newCapacity.setOwnerType(ownerType);
            newCapacity.setOwnerId(ownerId);
            newCapacity.setTotalCapacity(DEFAULT_TOTAL_CAPACITY);
            newCapacity.setUsedCapacity(0L);
            try {
                ragKbDao.insertCapacity(newCapacity, context);
                logger.info("初始化容量记录, ownerType={}, ownerId={}", ownerType, ownerId);
            } catch (Exception e) {
                logger.warn("初始化容量记录失败（可能已存在）: {}", e.getMessage());
            }
        }
    }

    private String resolveOwnerType(EntityContext context) {
        RagCapacity tenantCapacity = ragKbDao.findCapacity("tenant", context.getTenantId(), context);
        return tenantCapacity != null ? "tenant" : "user";
    }

    private Long resolveOwnerId(String ownerType, EntityContext context) {
        return "tenant".equals(ownerType) ? context.getTenantId() : context.getUserId();
    }

    private String generateCollectionName(RagKbRequest request, EntityContext context, Long kbId) {
        String attr = normalizeAttr(request);
        if (ATTR_GLOBAL.equals(attr)) {
            return "rag_global_" + kbId;
        }
        if (ATTR_PROJECT.equals(attr)) {
            return "rag_project_" + context.getTenantId() + "_" + kbId;
        }
        return "rag_user_" + context.getUserId() + "_" + kbId;
    }
}
