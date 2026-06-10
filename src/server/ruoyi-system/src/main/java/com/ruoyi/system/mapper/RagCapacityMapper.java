package com.ruoyi.system.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.RagCapacity;

/**
 * RAG容量 Mapper
 */
public interface RagCapacityMapper
{
    RagCapacity selectByOwner(@Param("ownerType") String ownerType, @Param("ownerId") Long ownerId);

    int insert(RagCapacity capacity);

    int updateUsedCapacity(@Param("ownerType") String ownerType, @Param("ownerId") Long ownerId,
            @Param("delta") Long delta);
}
