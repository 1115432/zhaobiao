package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.CakeRequirement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 打饼需求Mapper
 *
 * @author AI
 * @date 2026-02-24
 */
@Mapper
public interface CakeRequirementMapper extends BaseMapper<CakeRequirement> {

    /**
     * 查询当日最大需求单号序列号
     *
     * @param datePrefix 日期前缀，如 REQ20260224
     * @return 最大序列号
     */
    @Select("SELECT MAX(CAST(SUBSTRING(req_code, LENGTH(#{datePrefix}) + 1) AS UNSIGNED)) " +
            "FROM emc_cake_requirement WHERE req_code LIKE CONCAT(#{datePrefix}, '%') AND deleted = 0 FOR UPDATE")
    Integer getMaxSeqByDatePrefix(@Param("datePrefix") String datePrefix);
}
