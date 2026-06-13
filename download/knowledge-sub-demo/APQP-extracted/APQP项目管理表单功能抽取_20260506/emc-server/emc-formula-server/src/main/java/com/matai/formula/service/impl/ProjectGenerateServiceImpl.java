package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yitter.idgen.YitIdHelper;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.*;
import com.matai.formula.pojo.entity.*;
import com.matai.formula.service.IProjectGenerateService;
import com.matai.formula.service.IStageFormMatrixService;
import com.matai.formula.service.IStageTplService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目清单生成服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectGenerateServiceImpl implements IProjectGenerateService {

    private final IStageTplService stageTplService;
    private final IStageFormMatrixService stageFormMatrixService;
    private final ProjectStageMapper projectStageMapper;
    private final ProjectFormMapper projectFormMapper;
    private final FormTplMapper formTplMapper;
    private final ProjectMapper projectMapper;
    private final ProjectCategoryStageConfigMapper projectCategoryStageConfigMapper;
    private final ProjectCategoryStageFormRefMapper projectCategoryStageFormRefMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateProjectStagesAndForms(Project project) {
        Long projectId = project.getId();
        Long projectCategoryId = project.getProjectCategoryId();
        Long userId = LoginUtil.getLoginUserId();
        LocalDateTime now = LocalDateTime.now();

        // 1. 优先使用项目分类阶段配置，如果没有则使用全局阶段主数据
        List<ProjectCategoryStageConfig> categoryStageConfigs = null;
        List<StageTpl> stageTpls = null;
        boolean useCategoryStageConfig = false;
        
        if (projectCategoryId != null) {
            categoryStageConfigs = projectCategoryStageConfigMapper.selectByProjectCategoryId(projectCategoryId);
            useCategoryStageConfig = CollectionUtil.isNotEmpty(categoryStageConfigs);
        }
        
        if (!useCategoryStageConfig) {
            stageTpls = stageTplService.listEnabled();
            if (CollectionUtil.isEmpty(stageTpls)) {
                log.warn("项目[{}]创建时没有启用的阶段主数据", projectId);
                return;
            }
        }

        // 2. 生成项目阶段实例
        List<ProjectStage> projectStages = new ArrayList<>();
        Map<Long, Long> stageTplIdToProjectStageId = new HashMap<>();

        if (useCategoryStageConfig) {
            // 使用项目分类阶段配置生成阶段实例
            for (ProjectCategoryStageConfig stageConfig : categoryStageConfigs) {
                ProjectStage projectStage = new ProjectStage();
                projectStage.setId(YitIdHelper.nextId());
                projectStage.setProjectId(projectId);
                projectStage.setStageTplId(stageConfig.getId()); // 使用配置ID作为模板ID
                projectStage.setStageName(stageConfig.getStageName());
                projectStage.setStageOrder(stageConfig.getStageOrder());
                projectStage.setStatus("未开始");
                projectStage.setDeleted(0);
                projectStage.setCreateTime(now);
                projectStage.setUpdateTime(now);
                projectStage.setCreateBy(userId);
                projectStage.setUpdateBy(userId);
                projectStages.add(projectStage);

                stageTplIdToProjectStageId.put(stageConfig.getId(), projectStage.getId());
            }
        } else {
            // 使用全局阶段主数据生成阶段实例
            for (StageTpl stageTpl : stageTpls) {
                ProjectStage projectStage = new ProjectStage();
                projectStage.setId(YitIdHelper.nextId());
                projectStage.setProjectId(projectId);
                projectStage.setStageTplId(stageTpl.getId());
                projectStage.setStageName(stageTpl.getStageName());
                projectStage.setStageOrder(stageTpl.getStageOrder());
                projectStage.setStatus("未开始");
                projectStage.setDeleted(0);
                projectStage.setCreateTime(now);
                projectStage.setUpdateTime(now);
                projectStage.setCreateBy(userId);
                projectStage.setUpdateBy(userId);
                projectStages.add(projectStage);

                stageTplIdToProjectStageId.put(stageTpl.getId(), projectStage.getId());
            }
        }

        if (!projectStages.isEmpty()) {
            projectStageMapper.batchInsert(projectStages);
        }

        // 3. 生成项目表单实例（根据项目分类配置）
        List<ProjectForm> projectForms = new ArrayList<>();
        
        if (useCategoryStageConfig) {
            // 使用项目分类阶段配置生成表单实例
            projectForms = generateFormsFromCategoryConfig(project, projectCategoryId, stageTplIdToProjectStageId, userId, now);
        }

        if (!projectForms.isEmpty()) {
            projectFormMapper.batchInsert(projectForms);
        }

        log.info("项目[{}]生成{}个阶段实例和{}个表单实例，使用{}", projectId, projectStages.size(), projectForms.size(),
                useCategoryStageConfig ? "项目分类阶段配置" : "全局阶段主数据");
    }

    /**
     * 根据项目分类配置生成表单实例
     */
    private List<ProjectForm> generateFormsFromCategoryConfig(Project project, Long projectCategoryId,
            Map<Long, Long> stageTplIdToProjectStageId, Long userId, LocalDateTime now) {
        List<ProjectForm> projectForms = new ArrayList<>();
        Long projectId = project.getId();
        
        // 1. 查询项目分类的阶段配置
        List<ProjectCategoryStageConfig> stageConfigs = projectCategoryStageConfigMapper.selectByProjectCategoryId(projectCategoryId);
        if (CollectionUtil.isEmpty(stageConfigs)) {
            return projectForms;
        }
        
        // 2. 查询每个阶段关联的表单模板
        List<Long> stageConfigIds = stageConfigs.stream()
                .map(ProjectCategoryStageConfig::getId)
                .collect(Collectors.toList());
        
        List<ProjectCategoryStageFormRef> formRefs = projectCategoryStageFormRefMapper.selectByStageConfigIds(stageConfigIds);
        if (CollectionUtil.isEmpty(formRefs)) {
            return projectForms;
        }
        
        // 3. 查询表单模板详情
        List<Long> formTplIds = formRefs.stream()
                .map(ProjectCategoryStageFormRef::getFormTplId)
                .distinct()
                .collect(Collectors.toList());
        
        Map<Long, FormTpl> formTplMap = formTplMapper.selectList(new LambdaQueryWrapper<FormTpl>()
                .in(FormTpl::getId, formTplIds)
                )
                .stream()
                .collect(Collectors.toMap(FormTpl::getId, f -> f));
        
        // 4. 生成表单实例
        for (ProjectCategoryStageFormRef formRef : formRefs) {
            Long projectStageId = stageTplIdToProjectStageId.get(formRef.getStageConfigId());
            if (projectStageId == null) {
                continue;
            }
            
            FormTpl formTpl = formTplMap.get(formRef.getFormTplId());
            if (formTpl == null) {
                continue;
            }
            
            ProjectForm projectForm = new ProjectForm();
            projectForm.setId(YitIdHelper.nextId());
            projectForm.setProjectId(projectId);
            projectForm.setProjectStageId(projectStageId);
            projectForm.setFormTplId(formTpl.getId());
            projectForm.setFormName(formTpl.getFormName());
            projectForm.setFileCode(formTpl.getFileCode());
            projectForm.setPageKey(formTpl.getPageKey());
            projectForm.setContentOrder(formRef.getSequenceNumber()); // 使用跨阶段连续序号
            projectForm.setStatus("草稿");
            projectForm.setRevision(1);
            projectForm.setOwnerId(project.getOwnerId());
            projectForm.setOwnerName(project.getOwnerName());
            projectForm.setDeleted(0);
            projectForm.setCreateTime(now);
            projectForm.setUpdateTime(now);
            projectForm.setCreateBy(userId);
            projectForm.setUpdateBy(userId);
            projectForms.add(projectForm);
        }
        
        return projectForms;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void supplementFormsForNewCategory(Long projectId, Long newProductCategoryId) {
        Long userId = LoginUtil.getLoginUserId();
        LocalDateTime now = LocalDateTime.now();
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);

        // 1. 获取新产品分类的适用矩阵配置
        List<StageFormMatrix> matrixList = stageFormMatrixService.listApplicableByProductCategory(newProductCategoryId);
        if (CollectionUtil.isEmpty(matrixList)) {
            return;
        }

        // 2. 获取项目已有的阶段实例
        List<ProjectStage> existingStages = projectStageMapper.selectList(new LambdaQueryWrapper<ProjectStage>()
                .eq(ProjectStage::getProjectId, projectId));
        Map<Long, Long> stageTplIdToProjectStageId = existingStages.stream()
                .collect(Collectors.toMap(ProjectStage::getStageTplId, ProjectStage::getId));

        // 3. 获取项目已有的表单实例（按表单模板ID去重）
        List<ProjectForm> existingForms = projectFormMapper.selectList(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getProjectId, projectId));
        java.util.Set<Long> existingFormTplIds = existingForms.stream()
                .map(ProjectForm::getFormTplId)
                .collect(Collectors.toSet());

        // 4. 获取表单模板
        Map<Long, FormTpl> formTplMap = getFormTplMap(matrixList);

        // 5. 补齐新增的表单实例
        List<ProjectForm> newForms = new ArrayList<>();

        for (StageFormMatrix matrix : matrixList) {
            if (existingFormTplIds.contains(matrix.getFormTplId())) {
                continue;
            }

            Long projectStageId = stageTplIdToProjectStageId.get(matrix.getStageTplId());
            if (projectStageId == null) {
                continue;
            }

            FormTpl formTpl = formTplMap.get(matrix.getFormTplId());
            if (formTpl == null) {
                continue;
            }

            ProjectForm projectForm = new ProjectForm();
            projectForm.setId(YitIdHelper.nextId());
            projectForm.setProjectId(projectId);
            projectForm.setProjectStageId(projectStageId);
            projectForm.setFormTplId(formTpl.getId());
            projectForm.setFormName(formTpl.getFormName());
            projectForm.setFileCode(formTpl.getFileCode());
            projectForm.setPageKey(formTpl.getPageKey());
            projectForm.setStatus("草稿");
            projectForm.setRevision(1);
            if (project != null) {
                projectForm.setOwnerId(project.getOwnerId());
                projectForm.setOwnerName(project.getOwnerName());
            }
            projectForm.setDeleted(0);
            projectForm.setCreateTime(now);
            projectForm.setUpdateTime(now);
            projectForm.setCreateBy(userId);
            projectForm.setUpdateBy(userId);
            newForms.add(projectForm);
        }

        if (!newForms.isEmpty()) {
            projectFormMapper.batchInsert(newForms);
            log.info("项目[{}]切换分类后补齐{}个表单实例", projectId, newForms.size());
        }
    }

    /**
     * 获取表单模板映射
     */
    private Map<Long, FormTpl> getFormTplMap(List<StageFormMatrix> matrixList) {
        if (CollectionUtil.isEmpty(matrixList)) {
            return new HashMap<>();
        }
        List<Long> formTplIds = matrixList.stream()
                .map(StageFormMatrix::getFormTplId)
                .distinct()
                .collect(Collectors.toList());
        List<FormTpl> formTpls = formTplMapper.selectList(new LambdaQueryWrapper<FormTpl>()
                .in(FormTpl::getId, formTplIds)
                );
        return formTpls.stream().collect(Collectors.toMap(FormTpl::getId, f -> f));
    }
}
