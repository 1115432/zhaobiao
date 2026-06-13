package com.matai.formula.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.MapstructUtil;
import com.matai.formula.dao.MaterialCategoryMapper;
import com.matai.formula.dao.MaterialMapper;
import com.matai.formula.enums.ErrorMessage;
import com.matai.formula.enums.MaterialTypeEnum;
import com.matai.formula.enums.PropertyUseType;
import com.matai.formula.exception.request.RequestParamException;
import com.matai.formula.exception.request.RequestParamExistsException;
import com.matai.formula.pojo.bo.MaterialCategoryBo;
import com.matai.formula.pojo.bo.MaterialCategoryQuery;
import com.matai.formula.pojo.bo.PropertyUsageBo;
import com.matai.formula.pojo.bo.PropertyUsageQuery;
import com.matai.formula.pojo.entity.Material;
import com.matai.formula.pojo.entity.MaterialCategory;
import com.matai.formula.pojo.entity.MaterialIntermediateCategory;
import com.matai.formula.pojo.entity.PropertyUsage;
import com.matai.formula.pojo.vo.*;
import com.matai.formula.service.IMaterialCategoryService;
import com.matai.formula.service.IPropertyService;
import com.matai.formula.service.IPropertyUsageService;
import com.matai.formula.service.ISystemConfigService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 原料分类服务实现类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialCategoryServiceImpl extends ServiceImpl<MaterialCategoryMapper, MaterialCategory> implements IMaterialCategoryService {

    private final MaterialCategoryMapper materialCategoryMapper;
    private final MaterialMapper materialMapper;
    private final IPropertyUsageService propertyUsageService;
    private final IPropertyService propertyService;
    private final ISystemConfigService systemConfigService;

    private final String DEFAULT_INTERMEDIATE_USAGE_KEY_NAME = "intermediateUsage";
    private final Long DEFAULT_INTERMEDIATE_USAGE_ID = 1L;

    @Override
    public List<MaterialCategoryListVo> listCategory(MaterialCategoryQuery query) {
        PageUtil.buildSort(query.getSortParam(), Map.of(
                "categoryName", "category_name"));
        PageUtil.startPage(query.getPageParam());
        List<MaterialCategory> list = materialCategoryMapper.listByQuery(query);
        List<MaterialCategoryListVo> result = PageUtil.convertPage(list, MaterialCategoryListVo.class);

        // 批量查询属性列表和原料数量
        if (CollectionUtil.isNotEmpty(result)) {
            Set<Long> categoryIds = result.stream().map(MaterialCategoryListVo::getId).collect(Collectors.toSet());
            Map<Long, List<PropertyVo>> propertyMap = getPropertyListByDataIds(categoryIds);
            
            // 查询每个分类下的原料数量
            Map<Long, Integer> materialCountMap = getMaterialCountByCategories(categoryIds);
            
            result.forEach(item -> {
                List<PropertyVo> propertyList = propertyMap.get(item.getId());
                item.setPropertyList(propertyList != null ? propertyList : new ArrayList<>());
                item.setMaterialReferCount(materialCountMap.getOrDefault(item.getId(), 0));
            });
        }

        return PageUtil.copyPageInfo(list, result);
    }

    @Override
    public List<MaterialCategoryListVo> listMaterialAndIntermediateCategory(MaterialCategoryQuery query) {
        PageUtil.buildSort(query.getSortParam(), Map.of(
                "categoryName", "category_name"));
        PageUtil.startPage(query.getPageParam());
        List<MaterialIntermediateCategory> list = materialCategoryMapper.listMaterialAndIntermediateCategory(query);
        List<MaterialCategoryListVo> result = BeanUtil.copyToList(list, MaterialCategoryListVo.class);

        if (CollectionUtil.isNotEmpty(result)) {
            // 获取中间体类型的属性列表和粒度数据（功能2）
            List<PropertyVo> intermediatePropertyList = getIntermediatePropertyList();
            Integer intermediateEnableGranularityData = getIntermediateEnableGranularityData();

            // 获取原料类型的属性映射（功能1）
            Set<Long> materialCategoryIds = result.stream()
                    .filter(item -> item.getUseType() != null && item.getUseType() == 1)
                    .map(MaterialCategoryListVo::getId)
                    .collect(Collectors.toSet());
            Map<Long, List<PropertyVo>> materialPropertyMap = new HashMap<>();
            if (CollectionUtil.isNotEmpty(materialCategoryIds)) {
                materialPropertyMap = getPropertyListByDataIds(materialCategoryIds);
            }

            // 填充属性列表和粒度数据
            for (MaterialCategoryListVo item : result) {
                if (item.getUseType() != null && item.getUseType() == 1) {
                    // 原料类型：使用功能1的逻辑
                    List<PropertyVo> propertyList = materialPropertyMap.get(item.getId());
                    item.setPropertyList(propertyList != null ? propertyList : new ArrayList<>());
                } else if (item.getUseType() != null && item.getUseType() == 2) {
                    // 中间体类型：使用功能2的逻辑
                    item.setPropertyList(intermediatePropertyList);
                    item.setEnableGranularityData(intermediateEnableGranularityData);
                }
            }
        }

        return PageUtil.copyPageInfo(list, result);
    }

    @Override
    public MaterialCategoryDetailVo getCategory(Long id) {
        MaterialCategory category = materialCategoryMapper.selectOne(new LambdaQueryWrapper<MaterialCategory>()
                .eq(MaterialCategory::getId, id), false);
        if (Objects.isNull(category)) {
            throw RequestParamExistsException.notExists("id", id);
        }
        MaterialCategoryDetailVo result = MapstructUtil.convert(category, MaterialCategoryDetailVo.class);

        // 查询关联的属性列表
        List<PropertyVo> propertyList = getPropertyListByDataId(id);
        result.setPropertyList(propertyList);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCategory(MaterialCategoryBo bo) {
        MaterialCategory entity = MapstructUtil.convert(bo, MaterialCategory.class);
        materialCategoryMapper.insert(entity);
        Long categoryId = entity.getId();

        // 处理属性关联
        if (CollectionUtil.isNotEmpty(bo.getPropertyList())) {
            createPropertyUsages(categoryId, bo.getPropertyList());
        }

        return categoryId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(MaterialCategoryBo bo) {
        MaterialCategory existing = materialCategoryMapper.selectOne(new LambdaQueryWrapper<MaterialCategory>()
                .select(MaterialCategory::getId, MaterialCategory::getCategoryName, MaterialCategory::getSystem)
                .eq(MaterialCategory::getId, bo.getId()), false);
        if (existing == null) {
            throw RequestParamExistsException.notExists("id", bo.getId());
        }

        // 系统内置的原料类型不能修改名称
        if (Boolean.TRUE.equals(existing.getSystem()) && !StrUtil.equals(existing.getCategoryName(), bo.getCategoryName())) {
            throw new RequestParamException(ErrorMessage.E_10010, "categoryName", bo.getCategoryName(), "系统内置的原料类型不能修改名称");
        }

        // 对于系统内置的原料类型，只允许更新属性列表和粒度数据开关，不允许更新名称
        MaterialCategory entity = MapstructUtil.convert(bo, MaterialCategory.class);
        if (Boolean.TRUE.equals(existing.getSystem())) {
            // 保持原有名称不变
            entity.setCategoryName(existing.getCategoryName());
        }
        materialCategoryMapper.updateById(entity);

        // 处理属性关联的更新
        updatePropertyUsages(bo.getId(), bo.getPropertyList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Collection<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        List<MaterialCategory> existing = materialCategoryMapper.selectList(new LambdaQueryWrapper<MaterialCategory>()
                .select(MaterialCategory::getId, MaterialCategory::getSystem, MaterialCategory::getCategoryName)
                .in(MaterialCategory::getId, ids));
        if (CollectionUtil.isEmpty(existing)) {
            throw RequestParamExistsException.notExists("id", ids);
        }

        // 检查是否有系统内置的原料类型，系统内置的不能删除
        List<String> systemCategoryNames = existing.stream()
                .filter(category -> Boolean.TRUE.equals(category.getSystem()))
                .map(MaterialCategory::getCategoryName)
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(systemCategoryNames)) {
            throw new RequestParamException(ErrorMessage.E_10010, "ids", ids, "系统内置的原料类型不能删除：" + String.join("、", systemCategoryNames));
        }

        // 检查分类是否被原料或中间体引用
        List<Material> referencedMaterials = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                .select(Material::getId, Material::getMaterialName, Material::getMaterialType, Material::getCategoryId)
                .in(Material::getCategoryId, ids));
        
        if (CollectionUtil.isNotEmpty(referencedMaterials)) {
            // 按分类ID分组，统计每个分类被引用的情况
            Map<Long, List<Material>> materialsByCategory = referencedMaterials.stream()
                    .collect(Collectors.groupingBy(Material::getCategoryId));
            
            List<String> errorMessages = new ArrayList<>();
            for (MaterialCategory category : existing) {
                List<Material> materials = materialsByCategory.get(category.getId());
                if (CollectionUtil.isNotEmpty(materials)) {
                    // 统计原料和中间体的引用数量
                    long materialCount = materials.stream()
                            .filter(m -> MaterialTypeEnum.RAW_MATERIAL.getCode().equals(m.getMaterialType()))
                            .count();
                    long intermediateCount = materials.stream()
                            .filter(m -> MaterialTypeEnum.INTERMEDIATE.getCode().equals(m.getMaterialType()))
                            .count();
                    
                    List<String> parts = new ArrayList<>();
                    if (materialCount > 0) {
                        parts.add("原料" + materialCount + "个");
                    }
                    if (intermediateCount > 0) {
                        parts.add("中间体" + intermediateCount + "个");
                    }
                    
                    if (!parts.isEmpty()) {
                        errorMessages.add(category.getCategoryName() + "（被" + String.join("、", parts) + "引用）");
                    }
                }
            }
            
            if (CollectionUtil.isNotEmpty(errorMessages)) {
                throw new RequestParamException(ErrorMessage.E_10010, "ids", ids, 
                        "以下分类不能删除，因为被引用：" + String.join("；", errorMessages));
            }
        }

        // 清理属性使用关联记录
        propertyUsageService.remove(new LambdaQueryWrapper<PropertyUsage>()
                .in(PropertyUsage::getDataId, ids)
                .eq(PropertyUsage::getUseType, PropertyUseType.MATERIAL));

        materialCategoryMapper.deleteByIds(ids);
    }

    @Override
    public <T> void format(List<T> list, Function<T, Long> getId, BiConsumer<T, String> setName) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        Set<Long> ids = list.stream().map(getId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<MaterialCategory> existing = materialCategoryMapper.selectList(new LambdaQueryWrapper<MaterialCategory>()
                .select(MaterialCategory::getId, MaterialCategory::getCategoryName)
                .in(MaterialCategory::getId, ids));
        if (CollectionUtil.isEmpty(existing)) {
            return;
        }
        Map<Long, String> nameMap = existing.stream().collect(
                Collectors.toMap(MaterialCategory::getId, MaterialCategory::getCategoryName));
        list.forEach(each -> {
            Long id = getId.apply(each);
            if (Objects.nonNull(id)) {
                if (nameMap.get(id) != null) {
                    setName.accept(each, nameMap.get(id));
                }
            }
        });
    }

    /**
     * 创建属性使用关联
     */
    private void createPropertyUsages(Long categoryId, List<PropertyVo> propertyList) {
        for (PropertyVo property : propertyList) {
            PropertyUsageBo usageBo = new PropertyUsageBo();
            usageBo.setPropertyId(property.getId());
            usageBo.setDataId(categoryId);
            usageBo.setUseType(PropertyUseType.MATERIAL);
            usageBo.setIsRequire(property.getIsRequire());
            propertyUsageService.createPropertyUsage(usageBo);
        }
    }

    /**
     * 更新属性使用关联
     */
    private void updatePropertyUsages(Long categoryId, List<PropertyVo> newPropertyList) {
        // 删除该分类的所有属性使用关联
        propertyUsageService.remove(new LambdaQueryWrapper<PropertyUsage>()
                .eq(PropertyUsage::getDataId, categoryId)
                .eq(PropertyUsage::getUseType, PropertyUseType.MATERIAL));

        // 保存新的属性使用关联
        if (CollUtil.isNotEmpty(newPropertyList)) {
            createPropertyUsages(categoryId, newPropertyList);
        }
    }

    /**
     * 根据数据ID查询属性列表
     */
    private List<PropertyVo> getPropertyListByDataId(Long dataId) {
        PropertyUsageQuery query = new PropertyUsageQuery();
        query.setDataId(dataId);
        query.setUseType(PropertyUseType.MATERIAL);
        List<PropertyUsageVo> usages = propertyUsageService.listPropertyUsages(query);

        if (CollectionUtil.isEmpty(usages)) {
            return new ArrayList<>();
        }

        Map<Long, Integer> requireMap = usages.stream()
                .collect(Collectors.toMap(PropertyUsageVo::getPropertyId, PropertyUsageVo::getIsRequire));

        Set<Long> propertyIds = usages.stream()
                .map(PropertyUsageVo::getPropertyId)
                .collect(Collectors.toSet());

        List<PropertyVo> properties = new ArrayList<>();
        for (Long propertyId : propertyIds) {
            PropertyVo property = propertyService.getPropertyById(propertyId);
            if (property != null) {
                properties.add(property);
                property.setIsRequire(requireMap.get(propertyId));
            }
        }

        return properties;
    }

    /**
     * 查询每个分类下的原料数量
     */
    private Map<Long, Integer> getMaterialCountByCategories(Set<Long> categoryIds) {
        if (CollectionUtil.isEmpty(categoryIds)) {
            return new HashMap<>();
        }
        List<Material> materials = materialMapper.selectList(new LambdaQueryWrapper<Material>()
                .select(Material::getCategoryId)
                .eq(Material::getMaterialType, MaterialTypeEnum.RAW_MATERIAL.getCode())
                .in(Material::getCategoryId, categoryIds));
        
        return materials.stream()
                .collect(Collectors.groupingBy(Material::getCategoryId, Collectors.summingInt(m -> 1)));
    }

    /**
     * 批量查询属性列表
     */
    private Map<Long, List<PropertyVo>> getPropertyListByDataIds(Set<Long> dataIds) {
        Map<Long, List<PropertyVo>> result = new HashMap<>();

        for (Long dataId : dataIds) {
            List<PropertyVo> propertyList = getPropertyListByDataId(dataId);
            result.put(dataId, propertyList);
        }

        return result;
    }

    /**
     * 获取中间体类型的属性列表（功能2）
     */
    private List<PropertyVo> getIntermediatePropertyList() {
        PropertyUsageQuery query = new PropertyUsageQuery();
        query.setDataId(DEFAULT_INTERMEDIATE_USAGE_ID);
        query.setUseType(PropertyUseType.INTERMEDIATE);
        List<PropertyUsageVo> usages = propertyUsageService.listPropertyUsages(query);

        if (CollectionUtil.isEmpty(usages)) {
            return new ArrayList<>();
        }

        Set<Long> propertyIds = usages.stream()
                .map(PropertyUsageVo::getPropertyId)
                .collect(Collectors.toSet());

        List<PropertyVo> properties = new ArrayList<>();
        for (Long propertyId : propertyIds) {
            PropertyVo property = propertyService.getPropertyById(propertyId);
            if (property != null) {
                properties.add(property);
            }
        }

        return properties;
    }

    /**
     * 获取中间体类型的粒度数据开关状态（功能2）
     */
    private Integer getIntermediateEnableGranularityData() {
        SystemConfigVo config = systemConfigService.getConfigByName(DEFAULT_INTERMEDIATE_USAGE_KEY_NAME);
        int enableGranularityData = 0; // 默认关闭
        if (config != null && StringUtils.hasText(config.getJson())) {
            try {
                enableGranularityData = Integer.parseInt(config.getJson());
            } catch (Exception e) {
                log.warn("解析粒度数据配置失败: {}", e.getMessage());
            }
        }
        return enableGranularityData;
    }

}
