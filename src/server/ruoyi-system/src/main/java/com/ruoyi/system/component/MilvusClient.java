package com.ruoyi.system.component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Milvus REST API 客户端，不可用时优雅降级
 */
@Component
public class MilvusClient
{
    private static final Logger log = LoggerFactory.getLogger(MilvusClient.class);

    // BUG修复：默认值从127.0.0.1改为182.150.117.139，与application.yml一致
    @Value("${spring.ai.milvus.client.host:${rag.milvus.host:182.150.117.139}}")
    private String milvusHost;

    @Value("${spring.ai.milvus.client.port:${rag.milvus.port:19530}}")
    private int milvusPort;

    @Value("${rag.milvus.enabled:true}")
    private boolean milvusEnabled;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    private ObjectMapper objectMapper;

    @jakarta.annotation.PostConstruct
    public void init()
    {
        log.info("[MilvusClient] init: milvusHost='{}' (len={}), milvusPort={}, milvusEnabled={}, baseUrl='{}'",
                milvusHost, milvusHost != null ? milvusHost.length() : "null", milvusPort, milvusEnabled, baseUrl());
        // Trim whitespace that may come from environment variable
        if (milvusHost != null)
        {
            String trimmed = milvusHost.trim();
            if (!trimmed.equals(milvusHost))
            {
                log.warn("[MilvusClient] milvusHost contains whitespace, trimming: '{}' -> '{}'", milvusHost, trimmed);
                milvusHost = trimmed;
            }
        }
    }

    public boolean isAvailable()
    {
        if (!milvusEnabled)
        {
            return false;
        }
        try
        {
            java.net.URI url = uri("/v2/vectordb/collections/list");
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(Map.of(), headers());
            restTemplate.postForEntity(url, request, Map.class);
            return true;
        }
        catch (Exception e)
        {
            log.debug("Milvus unavailable: {}", e.getMessage());
            return false;
        }
    }

    public Map<String, Object> createCollection(String collectionName, Integer embeddingDimension,
            String indexType, String metricType, String description)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("collectionName", collectionName);
        if (!milvusEnabled)
        {
            result.put("status", "disabled");
            return result;
        }
        try
        {
            log.info("[MilvusClient] createCollection: baseUrl={}, collectionName={}", baseUrl(), collectionName);
            if (hasCollection(collectionName))
            {
                result.put("status", "already_exists");
                return result;
            }
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            requestBody.put("dimension", embeddingDimension != null ? embeddingDimension : 1024);
            requestBody.put("description", description);

            java.net.URI url = uri("/v2/vectordb/collections/create");
            log.info("[MilvusClient] POST url={}", url);
            restTemplate.postForEntity(url, new HttpEntity<>(requestBody, headers()), Map.class);

            Map<String, Object> indexBody = new HashMap<>();
            indexBody.put("collectionName", collectionName);
            indexBody.put("field_name", "vector");
            indexBody.put("index_type", indexType != null ? indexType : "IVF_FLAT");
            indexBody.put("metric_type", metricType != null ? metricType : "COSINE");
            restTemplate.postForEntity(uri("/v2/vectordb/indexes/create"),
                    new HttpEntity<>(indexBody, headers()), Map.class);

            result.put("status", "created");
            return result;
        }
        catch (Exception e)
        {
            String detail = e.getClass().getName() + ": " + e.getMessage();
            if (e.getCause() != null)
            {
                detail += " | cause=" + e.getCause().getClass().getName() + ": " + e.getCause().getMessage();
            }
            log.error("Create Milvus collection failed: {}, baseUrl={}, detail={}", collectionName, baseUrl(), detail, e);
            result.put("status", "error");
            result.put("error", detail);
            return result;
        }
    }

    public boolean deleteCollection(String collectionName)
    {
        if (!milvusEnabled)
        {
            return false;
        }
        try
        {
            Map<String, Object> body = Map.of("collectionName", collectionName);
            restTemplate.postForEntity(uri("/v2/vectordb/collections/drop"),
                    new HttpEntity<>(body, headers()), Map.class);
            return true;
        }
        catch (Exception e)
        {
            log.error("Delete Milvus collection failed: {}", collectionName, e);
            return false;
        }
    }

    public Map<String, Object> addDocuments(String collectionName, List<DocumentChunk> documents)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("collectionName", collectionName);
        if (!milvusEnabled || documents == null || documents.isEmpty())
        {
            result.put("addedCount", 0);
            return result;
        }
        try
        {
            List<Map<String, Object>> dataList = new ArrayList<>();
            long baseId = System.currentTimeMillis();
            for (int i = 0; i < documents.size(); i++)
            {
                DocumentChunk doc = documents.get(i);
                Map<String, Object> data = new HashMap<>();
                data.put("id", baseId + i);
                data.put("chunk_id", i);
                data.put("content", doc.getContent());
                data.put("file_id", doc.getFileId());
                data.put("kb_id", doc.getKbId());
                if (doc.getEmbedding() != null && !doc.getEmbedding().isEmpty())
                {
                    float[] arr = new float[doc.getEmbedding().size()];
                    for (int j = 0; j < doc.getEmbedding().size(); j++)
                    {
                        arr[j] = doc.getEmbedding().get(j);
                    }
                    data.put("vector", arr);
                }
                dataList.add(data);
            }
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            requestBody.put("data", dataList);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    uri("/v2/vectordb/entities/insert"),
                    new HttpEntity<>(requestBody, headers()), Map.class);
            result.put("addedCount", documents.size());
            result.put("response", response.getBody());
            return result;
        }
        catch (Exception e)
        {
            log.error("Milvus insert failed: {}", collectionName, e);
            result.put("addedCount", 0);
            result.put("error", e.getMessage());
            return result;
        }
    }

    public Map<String, Object> searchDocuments(String collectionName, String query,
            Integer topK, Double similarityThreshold, String filterExpression)
    {
        Map<String, Object> result = newSearchResult(collectionName, query);
        if (!milvusEnabled || !StringUtils.hasText(query))
        {
            return result;
        }
        try
        {
            ensureCollectionLoaded(collectionName);
            List<Float> vectorData = embeddingService.embed(query);
            if (vectorData.isEmpty())
            {
                return result;
            }
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            requestBody.put("data", Collections.singletonList(vectorData));
            requestBody.put("annsField", "vector");
            requestBody.put("limit", topK != null && topK > 0 ? topK : 5);
            requestBody.put("outputFields", Arrays.asList("content", "file_id", "kb_id", "chunk_id"));
            if (StringUtils.hasText(filterExpression))
            {
                requestBody.put("filter", filterExpression);
            }
            Map<String, Object> searchParams = new HashMap<>();
            searchParams.put("metricType", "COSINE");
            searchParams.put("params", new HashMap<String, Object>());
            requestBody.put("searchParams", searchParams);

            ResponseEntity<String> strResponse = restTemplate.exchange(
                    uri("/v2/vectordb/entities/search"),
                    HttpMethod.POST, new HttpEntity<>(requestBody, headers()), String.class);
            String bodyStr = strResponse.getBody();
            if (bodyStr == null || bodyStr.isEmpty())
            {
                result.put("error", "Milvus search empty body");
                return result;
            }
            JsonNode root = objectMapper.readTree(bodyStr);
            List<JsonNode> rawHits = new ArrayList<>();
            flattenHitJson(root.get("data"), rawHits);

            List<Map<String, Object>> parsedResults = new ArrayList<>();
            for (JsonNode hit : rawHits)
            {
                Double distance = hit.hasNonNull("distance") ? hit.get("distance").asDouble() : null;
                Double score = distance != null ? 1.0d - distance
                        : (hit.hasNonNull("score") ? hit.get("score").asDouble() : null);
                if (similarityThreshold != null && score != null && score < similarityThreshold)
                {
                    continue;
                }
                JsonNode entity = hit.get("entity");
                JsonNode contentNode = pickJsonField(entity, hit, "content");
                if (contentNode == null || contentNode.isNull())
                {
                    continue;
                }
                String contentStr = contentNode.asText();
                if (!StringUtils.hasText(contentStr))
                {
                    continue;
                }
                Map<String, Object> item = new HashMap<>();
                item.put("content", contentStr);
                item.put("distance", distance);
                item.put("score", score);
                item.put("fileId", jsonScalarToPlainString(pickJsonField(entity, hit, "file_id")));
                item.put("kbId", jsonScalarToPlainString(pickJsonField(entity, hit, "kb_id")));
                item.put("chunkId", jsonScalarToPlainString(pickJsonField(entity, hit, "chunk_id")));
                parsedResults.add(item);
            }
            result.put("resultCount", parsedResults.size());
            result.put("results", parsedResults);
            return result;
        }
        catch (Exception e)
        {
            log.error("Milvus search failed: {}", collectionName, e);
            result.put("error", e.getMessage());
            return result;
        }
    }

    public boolean deleteDocumentsByFileId(String collectionName, Long fileId)
    {
        if (!milvusEnabled || fileId == null)
        {
            return false;
        }
        try
        {
            String expr = "file_id in (" + fileId + ")";
            Map<String, Object> body = new HashMap<>();
            body.put("collectionName", collectionName);
            body.put("filter", expr);
            restTemplate.postForEntity(uri("/v2/vectordb/entities/delete"),
                    new HttpEntity<>(body, headers()), Map.class);
            return true;
        }
        catch (Exception e)
        {
            log.error("Milvus delete by file_id failed: {}", fileId, e);
            return false;
        }
    }

    private java.net.URI baseUrlUri()
    {
        try
        {
            return new java.net.URI("http", null, milvusHost.trim(), milvusPort, "", null, null);
        }
        catch (Exception e)
        {
            log.error("[MilvusClient] baseUrl URI construction failed: host='{}' port={}", milvusHost, milvusPort, e);
            return java.net.URI.create("http://" + milvusHost.trim() + ":" + milvusPort);
        }
    }

    private java.net.URI uri(String path)
    {
        return baseUrlUri().resolve(path);
    }

    private String baseUrl()
    {
        return baseUrlUri().toString();
    }

    private HttpHeaders headers()
    {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @SuppressWarnings("unchecked")
    private boolean hasCollection(String collectionName)
    {
        try
        {
            Map<String, Object> body = Map.of("collectionName", collectionName);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    uri("/v2/vectordb/collections/has"),
                    new HttpEntity<>(body, headers()), Map.class);
            if (response.getBody() != null && response.getBody().containsKey("data"))
            {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                return Boolean.TRUE.equals(data.get("value"));
            }
            return false;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private void ensureCollectionLoaded(String collectionName)
    {
        try
        {
            Map<String, Object> body = Map.of("collectionName", collectionName);
            restTemplate.postForEntity(uri("/v2/vectordb/collections/load"),
                    new HttpEntity<>(body, headers()), Map.class);
        }
        catch (Exception e)
        {
            log.warn("Load collection failed: {}", collectionName);
        }
    }

    private static Map<String, Object> newSearchResult(String collectionName, String query)
    {
        Map<String, Object> result = new HashMap<>();
        result.put("collectionName", collectionName);
        result.put("query", query);
        result.put("resultCount", 0);
        result.put("results", new ArrayList<>());
        return result;
    }

    private static void flattenHitJson(JsonNode dataObj, List<JsonNode> target)
    {
        if (dataObj == null || dataObj.isNull())
        {
            return;
        }
        if (dataObj.isObject())
        {
            target.add(dataObj);
            return;
        }
        if (dataObj.isArray())
        {
            for (JsonNode item : dataObj)
            {
                flattenHitJson(item, target);
            }
        }
    }

    private static JsonNode pickJsonField(JsonNode entity, JsonNode hit, String name)
    {
        if (entity != null && entity.has(name) && !entity.get(name).isNull())
        {
            return entity.get(name);
        }
        if (hit != null && hit.has(name) && !hit.get(name).isNull())
        {
            return hit.get(name);
        }
        return null;
    }

    private static String jsonScalarToPlainString(JsonNode n)
    {
        if (n == null || n.isNull())
        {
            return null;
        }
        if (n.isTextual())
        {
            return n.asText().trim();
        }
        if (n.isIntegralNumber())
        {
            return n.bigIntegerValue().toString();
        }
        return n.asText();
    }

    public static class DocumentChunk
    {
        private String content;
        private Long fileId;
        private Long kbId;
        private List<Float> embedding;

        public DocumentChunk(String content, Long fileId, Long kbId, List<Float> embedding)
        {
            this.content = content;
            this.fileId = fileId;
            this.kbId = kbId;
            this.embedding = embedding;
        }

        public String getContent()
        {
            return content;
        }

        public Long getFileId()
        {
            return fileId;
        }

        public Long getKbId()
        {
            return kbId;
        }

        public List<Float> getEmbedding()
        {
            return embedding;
        }
    }
}
