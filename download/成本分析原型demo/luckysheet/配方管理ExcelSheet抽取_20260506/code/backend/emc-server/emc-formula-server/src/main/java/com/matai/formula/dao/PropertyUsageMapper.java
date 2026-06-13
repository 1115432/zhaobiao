package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.PropertyUsageQuery;
import com.matai.formula.pojo.entity.PropertyUsage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 属性使用记录Mapper接口
 *
 * @author Matai
 * @date 2025-01-22
 */
@Mapper
public interface PropertyUsageMapper extends BaseMapper<PropertyUsage> {

    /**
     * 根据查询条件查询属性使用记录列表
     *
     * @param query 查询条件
     * @return 属性使用记录列表
     */
    List<PropertyUsage> listByQuery(@Param("query") PropertyUsageQuery query);

    /**
     * 根据属性ID查询使用记录
     *
     * @param propertyId 属性ID
     * @return 使用记录列表
     */
    List<PropertyUsage> listByPropertyId(@Param("propertyId") Long propertyId);

    /**
     * 根据数据ID和使用类型查询使用记录
     *
     * @param dataId  数据ID
     * @param useType 使用类型
     * @return 使用记录列表
     */
    List<PropertyUsage> listByDataIdAndUseType(@Param("dataId") Long dataId, @Param("useType") Integer useType);

    /**
     * 根据使用类型查询使用记录
     *
     * @param useType 使用类型
     * @return 使用记录列表
     */
    List<PropertyUsage> listByUseType(@Param("useType") Integer useType);
}