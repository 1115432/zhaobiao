package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.ProductCategoryMapper;
import com.matai.formula.dao.ProductCategoryProjectCategoryRefMapper;
import com.matai.formula.dao.ProjectCategoryMapper;
import com.matai.formula.pojo.bo.ProductCategoryQuery;
import com.matai.formula.pojo.dto.ProductCategoryCreateDto;
import com.matai.formula.pojo.dto.ProductCategoryUpdateDto;
import com.matai.formula.pojo.entity.ProductCategory;
import com.matai.formula.pojo.entity.ProductCategoryProjectCategoryRef;
import com.matai.formula.pojo.vo.ProductCategoryListVo;
import com.matai.formula.pojo.vo.ProjectCategoryOptionVo;
import com.matai.formula.service.IProductCategoryService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 产品分类服务实现类
 *
 * @author Matai
 * @date 2025-12-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl implements IProductCategoryService {

    private final ProductCategoryMapper productCategoryMapper;
    private final ProjectCategoryMapper projectCategoryMapper;
    private final ProductCategoryProjectCategoryRefMapper refMapper;

    @Override
    public List<ProductCategoryListVo> list(ProductCategoryQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<ProductCategoryListVo> voList = productCategoryMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }

        // 解析聚合字段（GROUP_CONCAT返回的字符串）为List
        for (ProductCategoryListVo vo : voList) {
            vo.setProjectCategoryIds(parseIds(vo));
            vo.setProjectCategoryNames(parseNames(vo));
        }

        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProductCategoryCreateDto dto) {
        // 1. 校验分类名称必填（已由@NotBlank校验）
        String categoryName = dto.getCategoryName().trim();

        // 2. 清理项目分类ID列表（去空、去重）
        List<Long> projectCategoryIds = cleanProjectCategoryIds(dto.getProjectCategoryIds());

        // 3. 校验项目分类ID均存在且未删除（非必填，有值时校验）
        validateProjectCategoryIds(projectCategoryIds);

        // 5. 校验分类名称唯一
        Integer count = productCategoryMapper.countByName(categoryName);
        if (count != null && count > 0) {
            throw new MataiException("产品分类名称已存在");
        }

        // 6. 保存产品分类主表记录
        ProductCategory entity = new ProductCategory();
        entity.setCategoryName(categoryName);
        entity.setCreateBy(LoginUtil.getLoginUserId());
        entity.setUpdateBy(LoginUtil.getLoginUserId());
        productCategoryMapper.insert(entity);

        // 7. 保存产品分类-项目分类关联关系
        saveRefRelations(entity.getId(), projectCategoryIds);

        // 8. 返回新建ID
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(ProductCategoryUpdateDto dto) {
        // 1. 校验ID必填（已由@NotNull校验）
        Long id = dto.getId();

        // 2. 校验数据存在
        ProductCategory existing = productCategoryMapper.selectOne(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getId, id), false);
        if (existing == null) {
            throw new MataiException("数据不存在");
        }

        // 3. 校验分类名称必填（已由@NotBlank校验）
        String categoryName = dto.getCategoryName().trim();

        // 4. 清理项目分类ID列表（去空、去重）
        List<Long> projectCategoryIds = cleanProjectCategoryIds(dto.getProjectCategoryIds());

        // 5. 校验项目分类ID均存在且未删除（非必填，有值时校验）
        validateProjectCategoryIds(projectCategoryIds);

        // 7. 校验分类名称唯一（排除自身）
        Integer count = productCategoryMapper.countByNameExcludeId(categoryName, id);
        if (count != null && count > 0) {
            throw new MataiException("产品分类名称已存在");
        }

        // 8. 更新产品分类主表记录（只更新需要的字段，避免create_time被覆盖为null）
        productCategoryMapper.update(null, new LambdaUpdateWrapper<ProductCategory>()
                .set(ProductCategory::getCategoryName, categoryName)
                .set(ProductCategory::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(ProductCategory::getId, id));

        // 9. 重建产品分类-项目分类关联关系
        refMapper.deleteByProductCategoryId(id);
        saveRefRelations(id, projectCategoryIds);

        // 10. 返回成功结果
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String delete(Long id) {
        // 1. 校验ID必填
        if (id == null) {
            return "not_found";
        }

        // 2. 校验数据存在
        ProductCategory existing = productCategoryMapper.selectOne(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getId, id), false);
        if (existing == null) {
            return "not_found";
        }

        // 3. 统计项目引用数量
        Integer refCount = productCategoryMapper.countProjectRef(id);

        // 4. 当引用数量大于0时，返回used
        if (refCount != null && refCount > 0) {
            return "used";
        }

        // 5. 执行逻辑删除
        productCategoryMapper.deleteById(id);

        // 同时逻辑删除关联关系
        refMapper.deleteByProductCategoryId(id);

        // 6. 返回ok
        return "ok";
    }

    /**
     * 清理项目分类ID列表（去空、去重）
     */
    private List<Long> cleanProjectCategoryIds(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 校验项目分类ID均存在且未删除
     */
    private void validateProjectCategoryIds(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        Integer validCount = projectCategoryMapper.countByIds(ids);
        if (validCount == null || validCount != ids.size()) {
            throw new MataiException("项目分类ID不合法（不存在或已删除）");
        }
    }

    /**
     * 保存关联关系
     */
    private void saveRefRelations(Long productCategoryId, List<Long> projectCategoryIds) {
        if (CollectionUtil.isEmpty(projectCategoryIds)) {
            return;
        }
        Long createBy = LoginUtil.getLoginUserId();
        // 注意：循环变量不可与方法参数 productCategoryId 同名，否则会遮蔽参数导致 product_category_id 被误写为项目分类 ID
        for (Long pjCategoryId : projectCategoryIds) {
            ProductCategoryProjectCategoryRef ref = new ProductCategoryProjectCategoryRef();
            ref.setProductCategoryId(productCategoryId);
            ref.setProjectCategoryId(pjCategoryId);
            ref.setCreateBy(createBy);
            refMapper.insert(ref);
        }
    }

    /**
     * 解析聚合的ID字符串为List
     */
    private List<Long> parseIds(ProductCategoryListVo vo) {
        String idsStr = vo.getProjectCategoryIdsStr();
        if (idsStr == null || idsStr.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(idsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    /**
     * 解析聚合的名称字符串为List
     */
    private List<String> parseNames(ProductCategoryListVo vo) {
        String namesStr = vo.getProjectCategoryNamesStr();
        if (namesStr == null || namesStr.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(namesStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectCategoryOptionVo> listProjectCategoryOptions() {
        return projectCategoryMapper.listEnabled().stream()
                .map(entity -> {
                    ProjectCategoryOptionVo vo = new ProjectCategoryOptionVo();
                    vo.setId(entity.getId());
                    vo.setCategoryName(entity.getCategoryName());
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
