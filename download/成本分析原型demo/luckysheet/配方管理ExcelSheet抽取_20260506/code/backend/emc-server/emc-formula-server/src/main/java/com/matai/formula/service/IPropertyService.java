package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.bo.PropertyBo;
import com.matai.formula.pojo.bo.PropertyQuery;
import com.matai.formula.pojo.entity.Property;
import com.matai.formula.pojo.vo.PropertyVo;

import java.util.List;

/**
 * 属性服务接口
 *
 * @author Matai
 * @date 2025-01-22
 */
public interface IPropertyService extends IService<Property> {

    /**
     * 分页查询属性列表
     *
     * @param query 查询条件
     * @return 属性列表
     */
    List<PropertyVo> listProperties(PropertyQuery query);

    /**
     * 根据ID查询属性详情
     *
     * @param id 属性ID
     * @return 属性详情
     */
    PropertyVo getPropertyById(Long id);

    /**
     * 创建属性
     *
     * @param propertyBo 属性业务对象
     * @return 属性ID
     */
    Long createProperty(PropertyBo propertyBo);

    /**
     * 更新属性
     *
     * @param propertyBo 属性业务对象
     * @return 是否成功
     */
    Boolean updateProperty(PropertyBo propertyBo);

    /**
     * 删除属性
     *
     * @param id 属性ID
     * @return 是否成功
     */
    Boolean deleteProperty(Long id);

    /**
     * 批量删除属性
     *
     * @param idList 属性ID列表
     * @return 是否成功
     */
    Boolean deleteProperties(List<Long> idList);
}