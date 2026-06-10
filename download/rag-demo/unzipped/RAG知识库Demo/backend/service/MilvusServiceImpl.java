package com.singulo.agentmanager.server.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.singulo.agentmanager.server.service.MilvusService;

/**
 * Milvus service implementation using REST API.
 */
@Service
public class MilvusServiceImpl implements MilvusService {

    private static final Logger logger = LoggerFactory.getLogger(MilvusServiceImpl.class);

    @Value("${spring.ai.milvus.client.host:192.168.10.205}")
    private String milvusHost;

    @Value("${spring.ai.milvus.client.port:19530}")
    private int milvusPort;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired(required = false)
    private EmbeddingModel embeddingModel;

    @Autowired(required = false)
    private ObjectMapper objectMapper;

    private ObjectMapper effectiveObjectMapper() {
        return objectMapper != null ? objectMapper : new ObjectMapper();
    }

    private String getBaseUrl() {
        return "http://" + milvusHost + ":" + milvusPort;
    }

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Override
    public Map<String, Object> createCollection(String collectionName, Integer embeddingDimension,
            String indexType, String metricType, String description) {
        try {
            if (hasCollection(collectionName)) {
                logger.info("Collection already exists: {}", collectionName);
                Map<String, Object> result = new HashMap<>();
                result.put("collectionName", collectionName);
                result.put("status", "already_exists");
                return result;
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            requestBody.put("dimension", embeddingDimension != null ? embeddingDimension : 1024);
            requestBody.put("description", description);

            String url = getBaseUrl() + "/v2/vectordb/collections/create";
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, getHeaders());
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            logger.info("Create collection response: {}", response.getBody());

            Map<String, Object> indexBody = new HashMap<>();
            indexBody.put("collectionName", collectionName);
            indexBody.put("field_name", "vector");
            indexBody.put("index_type", indexType != null ? indexType : "IVF_FLAT");
            indexBody.put("metric_type", metricType != null ? metricType : "COSINE");

            String indexUrl = getBaseUrl() + "/v2/vectordb/indexes/create";
            HttpEntity<Map<String, Object>> indexRequest = new HttpEntity<>(indexBody, getHeaders());
            restTemplate.postForEntity(indexUrl, indexRequest, Map.class);

            logger.info("Collection created: {}", collectionName);
            Map<String, Object> result = new HashMap<>();
            result.put("collectionName", collectionName);
            result.put("status", "created");
            return result;
        } catch (Exception e) {
            logger.error("Create collection failed: {}", collectionName, e);
            Map<String, Object> result = new HashMap<>();
            result.put("collectionName", collectionName);
            result.put("status", "error");
            result.put("error", e.getMessage());
            return result;
        }
    }

    @SuppressWarnings("unchecked")
    private boolean hasCollection(String collectionName) {
        try {
            String url = getBaseUrl() + "/v2/vectordb/collections/has";
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, getHeaders());
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getBody() != null && response.getBody().containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                return Boolean.TRUE.equals(data.get("value"));
            }
            return false;
        } catch (Exception e) {
            logger.warn("Check collection failed: {}", collectionName, e);
            return false;
        }
    }

    @Override
    public boolean deleteCollection(String collectionName) {
        try {
            String url = getBaseUrl() + "/v2/vectordb/collections/drop";
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, getHeaders());
            restTemplate.postForEntity(url, request, Map.class);

            logger.info("Collection deleted: {}", collectionName);
            return true;
        } catch (Exception e) {
            logger.error("Delete collection failed: {}", collectionName, e);
            return false;
        }
    }

    @Override
    public Map<String, Object> addDocuments(String collectionName, List<DocumentInfo> documents) {
        try {
            List<Map<String, Object>> dataList = new ArrayList<>();
            long baseId = System.currentTimeMillis();

            for (int i = 0; i < documents.size(); i++) {
                DocumentInfo doc = documents.get(i);
                Map<String, Object> data = new HashMap<>();
                data.put("id", baseId + i);
                data.put("chunk_id", i);
                data.put("content", doc.getContent());
                data.put("file_id", doc.getFileId() != null ? doc.getFileId() : baseId);
                data.put("kb_id", doc.getKbId() != null ? doc.getKbId() : baseId);

                if (doc.getEmbedding() != null && !doc.getEmbedding().isEmpty()) {
                    float[] vectorArray = new float[doc.getEmbedding().size()];
                    for (int j = 0; j < doc.getEmbedding().size(); j++) {
                        vectorArray[j] = doc.getEmbedding().get(j);
                    }
                    data.put("vector", vectorArray);
                }

                dataList.add(data);
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            requestBody.put("data", dataList);

            String url = getBaseUrl() + "/v2/vectordb/entities/insert";
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, getHeaders());
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            logger.info("Add documents success: collection={}, count={}, response={}",
                    collectionName, documents.size(), response.getBody());

            Map<String, Object> result = new HashMap<>();
            result.put("collectionName", collectionName);
            result.put("addedCount", documents.size());
            result.put("response", response.getBody());
            return result;
        } catch (Exception e) {
            logger.error("Add documents failed: {}", collectionName, e);
            Map<String, Object> result = new HashMap<>();
            result.put("collectionName", collectionName);
            result.put("addedCount", 0);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> searchDocuments(String collectionName, String query,
            Integer topK, Double similarityThreshold, String filterExpression) {
        try {
            Map<String, Object> result = newSearchResult(collectionName, query);

            if (query == null || query.trim().isEmpty()) {
                logger.warn("searchDocuments query is empty, collection={}", collectionName);
                return result;
            }
            if (embeddingModel == null) {
                logger.warn("EmbeddingModel not configured, skip Milvus search, collection={}", collectionName);
                return result;
            }

            ensureCollectionLoaded(collectionName);

            EmbeddingResponse embeddingResponse = embeddingModel.embedForResponse(Collections.singletonList(query));
            List<org.springframework.ai.embedding.Embedding> embeddingList = embeddingResponse.getResults();
            if (embeddingList == null || embeddingList.isEmpty()) {
                logger.warn("query embedding is empty, collection={}", collectionName);
                return result;
            }

            float[] embeddingValues = embeddingList.get(0).getOutput();
            List<Float> vectorData = new ArrayList<>();
            for (float v : embeddingValues) {
                vectorData.add(v);
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            requestBody.put("data", Collections.singletonList(vectorData));
            requestBody.put("annsField", "vector");
            requestBody.put("limit", topK != null && topK > 0 ? topK : 5);
            requestBody.put("outputFields", Arrays.asList("content", "file_id", "kb_id", "chunk_id"));
            if (filterExpression != null && !filterExpression.trim().isEmpty()) {
                requestBody.put("filter", filterExpression);
            }

            Map<String, Object> searchParams = new HashMap<>();
            searchParams.put("metricType", "COSINE");
            searchParams.put("params", new HashMap<String, Object>());
            requestBody.put("searchParams", searchParams);

            String url = getBaseUrl() + "/v2/vectordb/entities/search";
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, getHeaders());
            // 使用原始 JSON + JsonNode 解析，避免 RestTemplate 反序列化为 Map 时大整数变 double 丢精度
            ResponseEntity<String> strResponse = restTemplate.exchange(url, HttpMethod.POST, request, String.class);
            String bodyStr = strResponse.getBody();
            if (bodyStr == null || bodyStr.isEmpty()) {
                result.put("error", "Milvus search empty body");
                return result;
            }

            JsonNode root = effectiveObjectMapper().readTree(bodyStr);
            JsonNode dataNode = root.get("data");
            List<JsonNode> rawHits = new ArrayList<>();
            flattenHitJson(dataNode, rawHits);

            List<Map<String, Object>> parsedResults = new ArrayList<>();
            for (JsonNode hit : rawHits) {
                Double distance = hit.hasNonNull("distance") ? hit.get("distance").asDouble() : null;
                Double score = distance != null ? 1.0d - distance
                        : (hit.hasNonNull("score") ? hit.get("score").asDouble() : null);
                if (similarityThreshold != null && score != null && score < similarityThreshold) {
                    continue;
                }

                JsonNode entity = hit.get("entity");
                JsonNode contentNode = pickJsonField(entity, hit, "content");
                if (contentNode == null || contentNode.isNull()) {
                    continue;
                }
                String contentStr = jsonNodeToText(contentNode);
                if (contentStr == null || contentStr.isEmpty()) {
                    continue;
                }

                Map<String, Object> item = new HashMap<>();
                item.put("id", jsonScalarToPlainString(hit.get("id")));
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
        } catch (Exception e) {
            logger.error("Search documents failed: {}", collectionName, e);
            Map<String, Object> result = newSearchResult(collectionName, query);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public boolean deleteDocuments(String collectionName, List<String> documentIds) {
        try {
            List<Long> fileIdLongs = documentIds.stream()
                    .map(id -> {
                        try {
                            return Long.parseLong(id);
                        } catch (NumberFormatException e) {
                            return System.currentTimeMillis();
                        }
                    })
                    .collect(Collectors.toList());

            String expr = "file_id in " + fileIdLongs.toString().replace("[", "(").replace("]", ")");

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            requestBody.put("filter", expr);

            String url = getBaseUrl() + "/v2/vectordb/entities/delete";
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, getHeaders());
            restTemplate.postForEntity(url, request, Map.class);

            logger.info("Delete documents success: collection={}, count={}", collectionName, documentIds.size());
            return true;
        } catch (Exception e) {
            logger.error("Delete documents failed: {}", collectionName, e);
            return false;
        }
    }

    private void ensureCollectionLoaded(String collectionName) {
        try {
            String url = getBaseUrl() + "/v2/vectordb/collections/load";
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("collectionName", collectionName);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, getHeaders());
            restTemplate.postForEntity(url, request, Map.class);
        } catch (Exception e) {
            logger.warn("Load collection failed, continue search anyway: {}", collectionName, e);
        }
    }

    private Map<String, Object> newSearchResult(String collectionName, String query) {
        Map<String, Object> result = new HashMap<>();
        result.put("collectionName", collectionName);
        result.put("query", query);
        result.put("resultCount", 0);
        result.put("results", new ArrayList<>());
        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Object value) {
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void flattenHitObjects(Object dataObj, List<Map<String, Object>> target) {
        if (dataObj == null) {
            return;
        }
        if (dataObj instanceof Map) {
            target.add((Map<String, Object>) dataObj);
            return;
        }
        if (dataObj instanceof List) {
            List<?> list = (List<?>) dataObj;
            for (Object item : list) {
                flattenHitObjects(item, target);
            }
        }
    }

    private static void flattenHitJson(JsonNode dataObj, List<JsonNode> target) {
        if (dataObj == null || dataObj.isNull()) {
            return;
        }
        if (dataObj.isObject()) {
            target.add(dataObj);
            return;
        }
        if (dataObj.isArray()) {
            for (JsonNode item : dataObj) {
                flattenHitJson(item, target);
            }
        }
    }

    private static JsonNode pickJsonField(JsonNode entity, JsonNode hit, String name) {
        if (entity != null && entity.has(name) && !entity.get(name).isNull()) {
            return entity.get(name);
        }
        if (hit != null && hit.has(name) && !hit.get(name).isNull()) {
            return hit.get(name);
        }
        return null;
    }

    /**
     * Milvus 返回的 file_id/kb_id 等雪花 ID 必须用 JsonNode 按整数读入，避免经 Map+Double 后末位漂移（如 …600 变 …592）。
     */
    private static String jsonScalarToPlainString(JsonNode n) {
        if (n == null || n.isNull()) {
            return null;
        }
        if (n.isTextual()) {
            return n.asText().trim();
        }
        if (n.isIntegralNumber()) {
            return n.bigIntegerValue().toString();
        }
        if (n.isNumber()) {
            try {
                return n.decimalValue().toBigIntegerExact().toString();
            } catch (ArithmeticException ex) {
                return n.asText();
            }
        }
        return n.asText();
    }

    private static String jsonNodeToText(JsonNode n) {
        if (n == null || n.isNull()) {
            return null;
        }
        if (n.isTextual()) {
            return n.asText();
        }
        return n.asText();
    }

    private Double toDouble(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }
}
