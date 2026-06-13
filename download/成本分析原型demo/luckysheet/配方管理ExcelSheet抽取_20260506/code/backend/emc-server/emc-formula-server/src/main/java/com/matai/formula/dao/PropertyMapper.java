package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.PropertyQuery;
import com.matai.formula.pojo.entity.Property;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 属性Mapper接口
 *
 * @author Matai
 * @date 2025-01-22
 */
@Mapper
public interface PropertyMapper extends BaseMapper<Property> {

    /**
     * 根据查询条件查询属性列表
     *
     * @param query 查询条件
     * @return 属性列表
     */
    List<Property> listByQuery(@Param("query") PropertyQuery query);

    /**
     * 根据属性名称查询属性（精确匹配）
     *
     * @param propertyName 属性名称
     * @return 属性
     */
    Property getByPropertyName(@Param("propertyName") String propertyName);

    /**
     * 根据ID列表查询属性列表
     *
     * @param idList ID列表
     * @return 属性列表
     */
    List<Property> listByIdList(@Param("idList") List<Long> idList);
}