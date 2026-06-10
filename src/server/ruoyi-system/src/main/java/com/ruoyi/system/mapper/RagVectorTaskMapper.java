package com.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.RagVectorTask;

/**
 * RAG向量化任务 Mapper
 */
public interface RagVectorTaskMapper
{
    RagVectorTask selectById(@Param("id") Long id);

    int insert(RagVectorTask task);

    int update(RagVectorTask task);
}
