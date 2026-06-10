package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.RagKnowledgeBase;

/**
 * RAG知识库 Mapper
 */
public interface RagKnowledgeBaseMapper
{
    RagKnowledgeBase selectById(@Param("id") Long id);

    List<RagKnowledgeBase> selectList(@Param("userId") Long userId, @Param("attr") String attr);

    List<RagKnowledgeBase> selectMountableList(@Param("userId") Long userId);

    int insert(RagKnowledgeBase kb);

    int update(RagKnowledgeBase kb);

    int softDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int countByNameAndUser(@Param("name") String name, @Param("userId") Long userId, @Param("excludeId") Long excludeId);
}
