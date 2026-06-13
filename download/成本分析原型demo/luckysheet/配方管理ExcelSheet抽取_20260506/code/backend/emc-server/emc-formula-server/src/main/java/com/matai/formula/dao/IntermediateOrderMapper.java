package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.IntermediateOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author HuYiBao
 * @data 2025/9/10 16:00
 * @description
 */
@Mapper
public interface IntermediateOrderMapper extends BaseMapper<IntermediateOrder> {

    /**
     * 查询当日最大中间体批号序号
     * @param datePrefix 日期前缀（月日，如1216）
     * @return 最大序号
     */
    @Select("""
        SELECT MAX(CAST(SUBSTRING(JSON_UNQUOTE(JSON_EXTRACT(json, '$.batchNo')), 7, 2) AS UNSIGNED))
        FROM emc_intermediate_order
        WHERE JSON_UNQUOTE(JSON_EXTRACT(json, '$.batchNo')) LIKE CONCAT('YF', #{datePrefix}, '%') 
          AND deleted = 0
        """)
    Integer getMaxIntermediateBatchNoSeq(@Param("datePrefix") String datePrefix);

    /**
     * 查询当日最大中间体名称序号
     * @param namePrefix 名称前缀（中间体IM-年月日，如：中间体IM-20251216）
     * @return 最大序号
     */
    @Select("""
        SELECT MAX(CAST(SUBSTRING(JSON_UNQUOTE(JSON_EXTRACT(json, '$.intermediateName')), 15, 2) AS UNSIGNED))
        FROM emc_intermediate_order
        WHERE JSON_UNQUOTE(JSON_EXTRACT(json, '$.intermediateName')) LIKE CONCAT(#{namePrefix}, '%') 
          AND deleted = 0
        """)
    Integer getMaxIntermediateNameSeq(@Param("namePrefix") String namePrefix);
}
