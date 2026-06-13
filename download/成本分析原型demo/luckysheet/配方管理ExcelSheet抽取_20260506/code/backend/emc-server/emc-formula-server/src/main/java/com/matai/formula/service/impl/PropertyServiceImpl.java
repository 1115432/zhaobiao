package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.core.util.CollectionUtil;
import com.matai.formula.dao.MaterialMapper;
import com.matai.formula.dao.PropertyMapper;
import com.matai.formula.dao.PropertyUsageMapper;
import com.matai.formula.enums.PropertyUseType;
import com.matai.formula.pojo.bo.PropertyBo;
import com.matai.formula.pojo.bo.PropertyQuery;
import com.matai.formula.pojo.entity.Material;
import com.matai.formula.pojo.entity.Property;
import com.matai.formula.pojo.entity.PropertyUsage;
import com.matai.formula.pojo.vo.PropertyVo;
import com.matai.formula.service.IPropertyService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 属性服务实现类
 *
 * @author Matai
 * @date 2025-01-22
 */
@Service
@RequiredArgsConstructor
public class PropertyServiceImpl extends ServiceImpl<PropertyMapper, Property> implements IPropertyService {

    private final PropertyMapper propertyMapper;
    private final PropertyUsageMapper propertyUsageMapper;
    private final MaterialMapper materialMapper;

    @Override
    public List<PropertyVo> listProperties(PropertyQuery query) {
        // 如果未指定使用类型，默认查询通用类型
        if (query.getUseType() == null) {
            query.setUseType(PropertyUseType.GENERAL);
        }
        
        // 设置分页和排序
        PageUtil.buildSort(query.getSortParam(), Map.of(
                "propertyName", "property_name"
        ));
        PageUtil.startPage(query.getPageParam());

        // 执行查询
        List<Property> properties = propertyMapper.listByQuery(query);

        if (CollectionUtil.isEmpty(properties)) {
            return PageUtil.emptyPage(query.getPageParam());
        }

        // 手动转换每个实体，保持分页信息
        List<PropertyVo> voList = properties.stream().map(this::convertToVo).collect(Collectors.toList());
        
        // 填充使用记录（原料和中间体名称列表）
        fillUsageRecords(voList);

        return PageUtil.copyPageInfo(properties, voList);
    }

    @Override
    public PropertyVo getPropertyById(Long id) {
        Property property = this.getById(id);
        return property != null ? convertToVo(property) : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProperty(PropertyBo propertyBo) {
        // 检查属性名称是否已存在
        // Property existProperty = propertyMapper.getByPropertyName(propertyBo.getPropertyName());
        // if (existProperty != null) {
        //    throw new RuntimeException("属性名称已存在");
        // }

        Property property = new Property();
        BeanUtils.copyProperties(propertyBo, property);
        // 设置使用类型，如果为空则默认为通用类型
        if (propertyBo.getUseType() == null) {
            property.setUseType(PropertyUseType.GENERAL);
        }

        this.save(property);
        return property.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateProperty(PropertyBo propertyBo) {
        if (propertyBo.getId() == null) {
            throw new RuntimeException("属性ID不能为空");
        }

        // 检查属性是否存在
        Property existProperty = this.getById(propertyBo.getId());
        if (existProperty == null) {
            throw new RuntimeException("属性不存在");
        }

        // 检查属性名称是否已被其他属性使用
        // Property nameProperty = propertyMapper.getByPropertyName(propertyBo.getPropertyName());
        // if (nameProperty != null && !nameProperty.getId().equals(propertyBo.getId())) {
        //     throw new RuntimeException("属性名称已存在");
        // }

        Property property = new Property();
        BeanUtils.copyProperties(propertyBo, property);
        // 设置使用类型，如果为空则默认为通用类型
        if (propertyBo.getUseType() == null) {
            property.setUseType(PropertyUseType.GENERAL);
        }

        return this.updateById(property);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteProperty(Long id) {
        Property property = this.getById(id);
        if (property == null) {
            throw new RuntimeException("属性不存在");
        }
        // 检查属性是否被使用
        List<PropertyUsage> usages = propertyUsageMapper.listByPropertyId(id);
        if (CollectionUtil.isNotEmpty(usages)) {
            throw new RuntimeException("该属性已被使用，无法删除");
        }
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteProperties(List<Long> idList) {
        if (CollectionUtil.isEmpty(idList)) {
            return true;
        }
        return this.removeByIds(idList);
    }

    /**
     * 实体转换为VO
     */
    private PropertyVo convertToVo(Property property) {
        PropertyVo vo = new PropertyVo();
        BeanUtils.copyProperties(property, vo);
        return vo;
    }
    
    /**
     * 填充使用记录（原料和中间体名称列表）
     */
    private void fillUsageRecords(List<PropertyVo> voList) {
        if (CollectionUtil.isEmpty(voList)) {
            return;
        }

        // 1. 批量获取所有属性ID
        Set<Long> propertyIds = voList.stream()
                .map(PropertyVo::getId)
                .collect(Collectors.toSet());

        // 2. 批量查询属性使用关联记录
        List<PropertyUsage> allUsages = propertyUsageMapper.selectList(
                new LambdaQueryWrapper<PropertyUsage>()
                        .in(PropertyUsage::getPropertyId, propertyIds));

        if (CollectionUtil.isEmpty(allUsages)) {
            return;
        }

        // 3. 按属性ID分组
        Map<Long, List<PropertyUsage>> usageByPropertyId = allUsages.stream()
                .collect(Collectors.groupingBy(PropertyUsage::getPropertyId));

        // 4. 获取原料类型的分类ID
        Set<Long> materialCategoryIds = allUsages.stream()
                .filter(u -> u.getUseType() == PropertyUseType.MATERIAL)
                .map(PropertyUsage::getDataId)
                .collect(Collectors.toSet());

        // 5. 查询原料名称（按分类ID分组），过滤空名称
        Map<Long, List<String>> materialNamesByCategoryId = new HashMap<>();
        if (CollectionUtil.isNotEmpty(materialCategoryIds)) {
            List<Material> materials = materialMapper.selectList(
                    new LambdaQueryWrapper<Material>()
                            .eq(Material::getMaterialType, 1)
                            .in(Material::getCategoryId, materialCategoryIds)
                            .select(Material::getMaterialName, Material::getCategoryId));
            materialNamesByCategoryId = materials.stream()
                    .filter(m -> m.getMaterialName() != null && !m.getMaterialName().isEmpty())
                    .collect(Collectors.groupingBy(
                            Material::getCategoryId,
                            Collectors.mapping(Material::getMaterialName, Collectors.toList())));
        }

        // 6. 查询所有中间体名称（中间体属性是全局共享的，data_id为固定标识，不是分类ID）
        List<String> allIntermediateNames = new ArrayList<>();
        boolean hasIntermediateUsage = allUsages.stream()
                .anyMatch(u -> u.getUseType() == PropertyUseType.INTERMEDIATE);
        if (hasIntermediateUsage) {
            List<Material> intermediates = materialMapper.selectList(
                    new LambdaQueryWrapper<Material>()
                            .eq(Material::getMaterialType, 2)
                            .select(Material::getMaterialName));
            allIntermediateNames = intermediates.stream()
                    .map(Material::getMaterialName)
                    .filter(name -> name != null && !name.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
        }

        // 7. 填充每个属性的使用记录
        for (PropertyVo vo : voList) {
            List<PropertyUsage> usages = usageByPropertyId.get(vo.getId());
            if (CollectionUtil.isEmpty(usages)) {
                continue;
            }

            List<String> materialNames = new ArrayList<>();
            boolean hasIntermediate = false;

            for (PropertyUsage usage : usages) {
                // 原料类型(useType=2)
                if (usage.getUseType() == PropertyUseType.MATERIAL) {
                    Long categoryId = usage.getDataId();
                    List<String> names = materialNamesByCategoryId.get(categoryId);
                    if (CollectionUtil.isNotEmpty(names)) {
                        materialNames.addAll(names);
                    }
                }
                // 中间体类型(useType=3)
                if (usage.getUseType() == PropertyUseType.INTERMEDIATE) {
                    hasIntermediate = true;
                }
            }

            vo.setMaterialNameList(materialNames.stream().distinct().collect(Collectors.toList()));
            vo.setMiddleBodyNameList(hasIntermediate ? allIntermediateNames : new ArrayList<>());
        }
    }

}