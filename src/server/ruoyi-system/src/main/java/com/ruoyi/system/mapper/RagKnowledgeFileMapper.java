package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.RagKnowledgeFile;

/**
 * RAG知识库文件 Mapper
 */
public interface RagKnowledgeFileMapper
{
    RagKnowledgeFile selectById(@Param("id") Long id);

    List<RagKnowledgeFile> selectByKbId(@Param("kbId") Long kbId);

    int insert(RagKnowledgeFile file);

    int update(RagKnowledgeFile file);

    int softDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int softDeleteByKbId(@Param("kbId") Long kbId, @Param("updateBy") Long updateBy);
}
