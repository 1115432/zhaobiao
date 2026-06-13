package com.singulo.agentmanager.server.service;

import java.util.List;
import java.util.Map;

/**
 * Milvus向量库服务接口
 * 独立操作Milvus向量数据库
 */
public interface MilvusService {

    /**
     * 创建Collection
     */
    Map<String, Object> createCollection(String collectionName, Integer embeddingDimension,
            String indexType, String metricType, String description);

    /**
     * 删除Collection
     */
    boolean deleteCollection(String collectionName);

    /**
     * 添加文档到Collection
     * @param collectionName Collection名称
     * @param documents 文档列表（包含文本内容和向量）
     * @return 添加结果
     */
    Map<String, Object> addDocuments(String collectionName, List<DocumentInfo> documents);

    /**
     * 搜索文档
     */
    Map<String, Object> searchDocuments(String collectionName, String query,
            Integer topK, Double similarityThreshold, String filterExpression);

    /**
     * 删除文档
     */
    boolean deleteDocuments(String collectionName, List<String> documentIds);

    /**
     * 文档信息
     */
    class DocumentInfo {
        private String content;
        private Long fileId;
        private Long kbId;
        private List<Float> embedding; // 向量数据

        public DocumentInfo(String content, Long fileId, Long kbId) {
            this.content = content;
            this.fileId = fileId;
            this.kbId = kbId;
        }

        public DocumentInfo(String content, Long fileId, Long kbId, List<Float> embedding) {
            this.content = content;
            this.fileId = fileId;
            this.kbId = kbId;
            this.embedding = embedding;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public Long getFileId() {
            return fileId;
        }

        public void setFileId(Long fileId) {
            this.fileId = fileId;
        }

        public Long getKbId() {
            return kbId;
        }

        public void setKbId(Long kbId) {
            this.kbId = kbId;
        }

        public List<Float> getEmbedding() {
            return embedding;
        }

        public void setEmbedding(List<Float> embedding) {
            this.embedding = embedding;
        }
    }
}
