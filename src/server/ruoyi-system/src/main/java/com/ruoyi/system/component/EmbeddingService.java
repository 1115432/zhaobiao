package com.ruoyi.system.component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 文本向量化服务：优先 HTTP 端点，未配置时使用确定性哈希向量
 */
@Component
public class EmbeddingService
{
    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);
    private static final int DEFAULT_DIMENSION = 1024;

    @Value("${rag.embedding.url:}")
    private String embeddingUrl;

    @Value("${rag.embedding.provider:${spring.ai.model.embedding:}}")
    private String embeddingProvider;

    @Value("${rag.embedding.ollama.base-url:${spring.ai.ollama.base-url:http://182.150.117.139:11434}}")
    private String ollamaBaseUrl;

    @Value("${rag.embedding.ollama.model:${spring.ai.ollama.embedding.options.model:bge-m3:latest}}")
    private String ollamaModel;

    @Value("${rag.embedding.truncate:${spring.ai.ollama.embedding.options.truncate:true}}")
    private boolean ollamaTruncate;

    @Value("${rag.embedding.dimension:${spring.ai.ollama.embedding.options.dimension:1024}}")
    private int dimension;

    @Autowired(required = false)
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public boolean isHttpConfigured()
    {
        return StringUtils.hasText(embeddingUrl);
    }

    public boolean isOllamaConfigured()
    {
        return "ollama".equalsIgnoreCase(embeddingProvider) && StringUtils.hasText(ollamaBaseUrl);
    }

    public int getDimension()
    {
        return dimension > 0 ? dimension : DEFAULT_DIMENSION;
    }

    public List<Float> embed(String text)
    {
        if (!StringUtils.hasText(text))
        {
            return Collections.emptyList();
        }
        if (isOllamaConfigured() && restTemplate != null)
        {
            try
            {
                List<Float> ollamaResult = embedViaOllama(text);
                if (ollamaResult != null && !ollamaResult.isEmpty())
                {
                    return ollamaResult;
                }
            }
            catch (Exception e)
            {
                log.warn("Ollama embedding failed, fallback to hash: {}", e.getMessage());
            }
        }
        if (isHttpConfigured() && restTemplate != null)
        {
            try
            {
                List<Float> httpResult = embedViaHttp(text);
                if (httpResult != null && !httpResult.isEmpty())
                {
                    return httpResult;
                }
            }
            catch (Exception e)
            {
                log.warn("HTTP embedding failed, fallback to hash: {}", e.getMessage());
            }
        }
        return hashEmbed(text, getDimension());
    }

    public List<List<Float>> embedBatch(List<String> texts)
    {
        List<List<Float>> results = new ArrayList<>();
        if (texts == null)
        {
            return results;
        }
        for (String text : texts)
        {
            results.add(embed(text));
        }
        return results;
    }

    private List<Float> embedViaOllama(String text) throws Exception
    {
        String input = text;
        if (ollamaTruncate && input.length() > 8000)
        {
            input = input.substring(0, 8000);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
                "model", ollamaModel,
                "input", input);
        String base = ollamaBaseUrl.endsWith("/") ? ollamaBaseUrl.substring(0, ollamaBaseUrl.length() - 1) : ollamaBaseUrl;
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(base + "/api/embed", request, String.class);
        if (response.getBody() == null)
        {
            return embedViaOllamaLegacy(base, input, headers);
        }
        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode embeddings = root.path("embeddings");
        if (embeddings.isArray() && embeddings.size() > 0)
        {
            return jsonArrayToVector(embeddings.get(0));
        }
        JsonNode embedding = root.path("embedding");
        if (embedding.isArray())
        {
            return jsonArrayToVector(embedding);
        }
        return embedViaOllamaLegacy(base, input, headers);
    }

    private List<Float> embedViaOllamaLegacy(String base, String input, HttpHeaders headers) throws Exception
    {
        Map<String, Object> body = Map.of(
                "model", ollamaModel,
                "prompt", input);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(base + "/api/embeddings", request, String.class);
        if (response.getBody() == null)
        {
            return null;
        }
        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode embedding = root.path("embedding");
        if (!embedding.isArray())
        {
            return null;
        }
        return jsonArrayToVector(embedding);
    }

    private List<Float> jsonArrayToVector(JsonNode embedding)
    {
        List<Float> vec = new ArrayList<>();
        for (JsonNode n : embedding)
        {
            vec.add((float) n.asDouble());
        }
        return vec;
    }

    private List<Float> embedViaHttp(String text) throws Exception
    {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of("input", text);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(embeddingUrl, request, String.class);
        if (response.getBody() == null)
        {
            return null;
        }
        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode embedding = root.path("embedding");
        if (embedding.isMissingNode())
        {
            embedding = root.path("data").path(0).path("embedding");
        }
        if (!embedding.isArray())
        {
            return null;
        }
        List<Float> vec = new ArrayList<>();
        for (JsonNode n : embedding)
        {
            vec.add((float) n.asDouble());
        }
        return vec;
    }

    /**
     * 确定性哈希向量，保证无外部服务时构建与检索可运行
     */
    static List<Float> hashEmbed(String text, int dim)
    {
        float[] vec = new float[dim];
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < dim; i++)
        {
            int h = 0x811C9DC5;
            for (int j = 0; j < bytes.length; j++)
            {
                h ^= (bytes[j] & 0xFF) + i;
                h *= 0x01000193;
            }
            vec[i] = (float) Math.sin(h) * 0.5f;
        }
        float norm = 0f;
        for (float v : vec)
        {
            norm += v * v;
        }
        norm = (float) Math.sqrt(norm);
        if (norm > 0)
        {
            for (int i = 0; i < dim; i++)
            {
                vec[i] /= norm;
            }
        }
        List<Float> result = new ArrayList<>(dim);
        for (float v : vec)
        {
            result.add(v);
        }
        return result;
    }
}
