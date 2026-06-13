package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.core.exception.MataiException;
import com.matai.formula.dao.*;
import com.matai.formula.pojo.bo.ProjectCategoryConfigQuery;
import com.matai.formula.pojo.bo.ProjectCategoryProductRefCount;
import com.matai.formula.pojo.dto.ProjectCategoryDTO;
import com.matai.formula.pojo.entity.ProductCategoryProjectCategoryRef;
import com.matai.formula.pojo.entity.Project;
import com.matai.formula.pojo.entity.ProjectCategory;
import com.matai.formula.pojo.vo.ProjectCategoryVO;
import com.matai.formula.service.IProjectCategoryConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目分类配置服务实现类
 *
 * @author AI
 * @date 2026-01-09
 */
@Service
@RequiredArgsConstructor
public class ProjectCategoryConfigServiceImpl extends ServiceImpl<ProjectCategoryMapper, ProjectCategory>
        implements IProjectCategoryConfigService {

    private final ProjectCategoryMapper projectCategoryMapper;
    private final ProjectCategoryStageConfigMapper stageConfigMapper;
    private final ProjectCategoryStageFormRefMapper stageFormRefMapper;
    private final ProjectMapper projectMapper;
    private final ProductCategoryProjectCategoryRefMapper refMapper;

    @Override
    public List<ProjectCategoryVO> listCategories(ProjectCategoryConfigQuery query) {
        // 1. 构建查询条件
        LambdaQueryWrapper<ProjectCategory> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getCategoryName())) {
            wrapper.like(ProjectCategory::getCategoryName, query.getCategoryName());
        }

        if (query.getEnabled() != null) {
            wrapper.eq(ProjectCategory::getEnabled, query.getEnabled() ? 1 : 0);
        }

        if (query.getProductCategoryId() != null) {
            // 通过中间表查询该产品分类关联的项目分类ID列表
            LambdaQueryWrapper<ProductCategoryProjectCategoryRef> refWrapper = new LambdaQueryWrapper<>();
            refWrapper.eq(ProductCategoryProjectCategoryRef::getProductCategoryId, query.getProductCategoryId());
            List<Long> projectCategoryIds = refMapper.selectList(refWrapper).stream()
                    .map(ProductCategoryProjectCategoryRef::getProjectCategoryId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(projectCategoryIds)) {
                return new ArrayList<>();
            }
            wrapper.in(ProjectCategory::getId, projectCategoryIds);
        }

        // 按更新时间倒序排序
        wrapper.orderByDesc(ProjectCategory::getUpdateTime);

        // 2. 查询项目分类列表
        List<ProjectCategory> categories = projectCategoryMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(categories)) {
            return new ArrayList<>();
        }

        // 3. 批量查询表单模板数量、产品分类绑定情况
        List<Long> categoryIds = categories.stream()
                .map(ProjectCategory::getId)
                .collect(Collectors.toList());
        Map<Long, Integer> formCountMap = getFormTemplateCountMap(categoryIds);
        Map<Long, Boolean> boundMap = getProductCategoryBoundMap(categoryIds);

        // 4. 组装VO并返回
        return categories.stream()
                .map(category -> convertToVO(
                        category,
                        formCountMap.getOrDefault(category.getId(), 0),
                        Boolean.TRUE.equals(boundMap.get(category.getId()))))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectCategoryVO createCategory(ProjectCategoryDTO dto) {
        // 1. 去除名称首尾空格
        String categoryName = dto.getCategoryName().trim();

        // 2. 校验名称唯一性
        LambdaQueryWrapper<ProjectCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectCategory::getCategoryName, categoryName);
        Long count = projectCategoryMapper.selectCount(wrapper);
        if (count > 0) {
            throw new MataiException("项目分类已存在");
        }

        // 3. 创建项目分类实体（默认未启用）
        ProjectCategory category = new ProjectCategory();
        category.setCategoryName(categoryName);
        category.setEnabled(0);

        // 4. 保存到数据库
        projectCategoryMapper.insert(category);

        // 5. 返回VO（新建时尚无产品分类绑定）
        return convertToVO(category, 0, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectCategoryVO updateCategory(Long id, ProjectCategoryDTO dto) {
        // 1. 查询项目分类是否存在
        ProjectCategory category = projectCategoryMapper.selectById(id);
        if (category == null) {
            throw new MataiException("项目分类不存在");
        }

        // 2. 去除名称首尾空格
        String categoryName = dto.getCategoryName().trim();

        // 3. 校验名称唯一性（排除自身）
        LambdaQueryWrapper<ProjectCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectCategory::getCategoryName, categoryName)
               .ne(ProjectCategory::getId, id);
        Long count = projectCategoryMapper.selectCount(wrapper);
        if (count > 0) {
            throw new MataiException("项目分类已存在");
        }

        // 4. 使用LambdaUpdateWrapper只更新categoryName字段，避免覆盖create_time
        LambdaUpdateWrapper<ProjectCategory> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProjectCategory::getId, id)
                     .set(ProjectCategory::getCategoryName, categoryName);
        projectCategoryMapper.update(null, updateWrapper);
        
        // 重新查询更新后的数据
        category = projectCategoryMapper.selectById(id);

        // 5. 查询表单模板数量
        Integer formCount = stageFormRefMapper.countByProjectCategoryId(id);

        boolean productCategoryBound = refMapper.selectCount(new LambdaQueryWrapper<ProductCategoryProjectCategoryRef>()
                .eq(ProductCategoryProjectCategoryRef::getProjectCategoryId, id)) > 0;

        // 6. 返回VO
        return convertToVO(category, formCount, productCategoryBound);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        // 1. 查询项目分类是否存在
        ProjectCategory category = projectCategoryMapper.selectById(id);
        if (category == null) {
            throw new MataiException("项目分类不存在");
        }

        // 2. 检查是否被项目引用
        LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
        projectWrapper.eq(Project::getProjectCategoryId, id);
        Long projectCount = projectMapper.selectCount(projectWrapper);
        if (projectCount > 0) {
            throw new MataiException("已被项目使用，不允许删除");
        }

        // 3. 已与产品分类绑定则不可删除（无论启用与否）
        Long refCount = refMapper.selectCount(new LambdaQueryWrapper<ProductCategoryProjectCategoryRef>()
                .eq(ProductCategoryProjectCategoryRef::getProjectCategoryId, id));
        if (refCount != null && refCount > 0) {
            throw new MataiException("该项目分类已与产品分类绑定，不允许删除；请先在「产品分类管理」中解除绑定");
        }

        // 4. 仅允许删除「未绑定且已停用」的分类
        if (category.getEnabled() != null && category.getEnabled() == 1) {
            throw new MataiException("启用中的项目分类不允许删除，请先停用");
        }

        // 5. 逻辑删除项目分类
        projectCategoryMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableCategory(Long id) {
        // 1. 查询项目分类是否存在
        ProjectCategory category = projectCategoryMapper.selectById(id);
        if (category == null) {
            throw new MataiException("项目分类不存在");
        }

        // 2. 检查是否已配置阶段
        Integer stageCount = stageConfigMapper.countByProjectCategoryId(id);
        if (stageCount == null || stageCount == 0) {
            throw new MataiException("请先完成流程配置后再启用");
        }

        // 3. 检查阶段是否已配置表单模板
        Integer formCount = stageFormRefMapper.countByProjectCategoryId(id);
        if (formCount == null || formCount == 0) {
            throw new MataiException("请先完成流程配置后再启用");
        }

        // 4. 使用LambdaUpdateWrapper只更新enabled字段，避免覆盖create_time
        LambdaUpdateWrapper<ProjectCategory> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProjectCategory::getId, id)
                     .set(ProjectCategory::getEnabled, 1);
        projectCategoryMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableCategory(Long id) {
        // 1. 查询项目分类是否存在
        ProjectCategory category = projectCategoryMapper.selectById(id);
        if (category == null) {
            throw new MataiException("项目分类不存在");
        }

        // 2. 使用LambdaUpdateWrapper只更新enabled字段，避免覆盖create_time
        LambdaUpdateWrapper<ProjectCategory> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProjectCategory::getId, id)
                     .set(ProjectCategory::getEnabled, 0);
        projectCategoryMapper.update(null, updateWrapper);
    }

    /**
     * 项目分类是否已被任意产品分类绑定（未删除的关联行）
     */
    private Map<Long, Boolean> getProductCategoryBoundMap(List<Long> projectCategoryIds) {
        if (CollectionUtils.isEmpty(projectCategoryIds)) {
            return new HashMap<>();
        }
        List<ProjectCategoryProductRefCount> rows = refMapper.countProductRefByProjectCategoryIds(projectCategoryIds);
        Map<Long, Boolean> map = new HashMap<>();
        for (Long id : projectCategoryIds) {
            map.put(id, false);
        }
        for (ProjectCategoryProductRefCount row : rows) {
            int n = row.getRefCount() != null ? row.getRefCount() : 0;
            map.put(row.getProjectCategoryId(), n > 0);
        }
        return map;
    }

    /**
     * 批量获取表单模板数量
      */
    private Map<Long, Integer> getFormTemplateCountMap(List<Long> categoryIds) {
        return categoryIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            Integer count = stageFormRefMapper.countByProjectCategoryId(id);
                            return count != null ? count : 0;
                        }
                ));
    }

    /**
     * 转换为VO
     */
    private ProjectCategoryVO convertToVO(ProjectCategory category, Integer formTemplateCount,
                                            boolean productCategoryBound) {
        ProjectCategoryVO vo = new ProjectCategoryVO();
        vo.setId(category.getId());
        vo.setCategoryName(category.getCategoryName());
        vo.setProductCategoryId(category.getProductCategoryId());
        vo.setEnabled(category.getEnabled() != null && category.getEnabled() == 1);
        vo.setProductCategoryBound(productCategoryBound);
        vo.setFormTemplateCount(formTemplateCount);
        vo.setCreateTime(category.getCreateTime());
        vo.setUpdateTime(category.getUpdateTime());
        return vo;
    }
}
