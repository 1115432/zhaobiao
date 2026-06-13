package com.matai.formula.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.yitter.idgen.YitIdHelper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.ProjectCategoryStageConfigMapper;
import com.matai.formula.dao.ProjectCategoryStageFormRefMapper;
import com.matai.formula.dao.ProjectFormMapper;
import com.matai.formula.dao.ProjectMapper;
import com.matai.formula.dao.ProjectStageMapper;
import com.matai.formula.dao.ReviewTaskMapper;
import com.matai.formula.pojo.dto.ProjectFormSaveDto;
import com.matai.formula.pojo.dto.ProjectFormSubmitDto;
import com.matai.formula.pojo.entity.Project;
import com.matai.formula.pojo.entity.ProjectCategoryStageConfig;
import com.matai.formula.pojo.entity.ProjectCategoryStageFormRef;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ProjectFormSnapshot;
import com.matai.formula.pojo.entity.ProjectStage;
import com.matai.formula.pojo.entity.ReviewTask;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.ProjectFormDetailVo;
import com.matai.formula.pojo.vo.ProjectFormListVo;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.IFormReferenceResolveService;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.IProjectFormSnapshotService;
import com.matai.formula.service.IProjectFormService;
import com.matai.formula.service.IUnifiedProjectFormFacade;
import com.matai.formula.service.form.FormDocumentLegacyConverter;
import com.matai.formula.service.reference.FormReferenceResolveResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 项目表单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectFormServiceImpl implements IProjectFormService {

    private final ProjectMapper projectMapper;
    private final ProjectStageMapper projectStageMapper;
    private final ProjectFormMapper projectFormMapper;
    private final ProjectCategoryStageConfigMapper projectCategoryStageConfigMapper;
    private final ProjectCategoryStageFormRefMapper projectCategoryStageFormRefMapper;
    private final IFormTplMetaService formTplMetaService;
    private final IUnifiedProjectFormFacade unifiedProjectFormFacade;
    private final IProjectFormSnapshotService projectFormSnapshotService;
    private final IFormReferenceResolveService formReferenceResolveService;
    private final FormDocumentLegacyConverter formDocumentLegacyConverter;
    private final ReviewTaskMapper reviewTaskMapper;
    private final ObjectMapper objectMapper;

    @Override
    public ProjectFormListVo listByProjectId(Long projectId) {
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }

        List<ProjectStage> stages = projectStageMapper.selectList(new LambdaQueryWrapper<ProjectStage>()
                .eq(ProjectStage::getProjectId, projectId)
                .orderByAsc(ProjectStage::getStageOrder));

        List<ProjectForm> allForms = projectFormMapper.selectList(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getProjectId, projectId));

        Set<Long> configuredFormTplIds = getConfiguredFormTplIds(project.getProjectCategoryId());
        List<ProjectForm> filteredForms = allForms.stream()
                .filter(form -> configuredFormTplIds.isEmpty() || configuredFormTplIds.contains(form.getFormTplId()))
                .collect(Collectors.toList());

        ProjectFormListVo vo = new ProjectFormListVo();
        vo.setProjectId(projectId);
        vo.setProjectName(project.getProjectName());
        vo.setStages(convertStages(stages));
        vo.setForms(convertForms(filteredForms));
        return vo;
    }

    @Override
    public ProjectFormDetailVo getDetailById(Long formId) {
        return getDetailById(formId, null);
    }

    @Override
    public ProjectFormDetailVo getDetailById(Long formId, Integer revision) {
        ProjectForm form = getForm(formId);
        if (unifiedProjectFormFacade.supports(form.getPageKey())) {
            return unifiedProjectFormFacade.load(formId, revision);
        }
        ProjectForm contentCarrier = resolveFormForRevision(form, revision);
        ProjectStage stage = projectStageMapper.selectOne(new LambdaQueryWrapper<ProjectStage>()
                .eq(ProjectStage::getId, contentCarrier.getProjectStageId()), false);
        Project project = contentCarrier.getProjectId() == null ? null : projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, contentCarrier.getProjectId()), false);
        FormMetaVO formMeta = getFormTemplateMeta(form.getFormTplId());
        FormDocument document = formDocumentLegacyConverter.fromLegacy(
                contentCarrier,
                parseLegacyFormContent(contentCarrier.getFormContent()),
                formMeta
        );
        FormReferenceResolveResult referenceResult = formReferenceResolveService.resolve(form, revision, document, formMeta);

        ProjectFormDetailVo vo = new ProjectFormDetailVo();
        vo.setId(contentCarrier.getId());
        vo.setFormName(contentCarrier.getFormName());
        vo.setStageName(stage == null ? "" : stage.getStageName());
        vo.setPlanCompleteDate(contentCarrier.getPlanCompleteDate());
        vo.setStatus(contentCarrier.getStatus());
        vo.setDepartmentId(contentCarrier.getDepartmentId());
        vo.setDepartmentName(contentCarrier.getDepartmentName());
        vo.setOwnerId(contentCarrier.getOwnerId());
        vo.setOwnerName(contentCarrier.getOwnerName());
        vo.setReviewerId(contentCarrier.getReviewerId());
        vo.setReviewerName(contentCarrier.getReviewerName());
        vo.setProjectId(contentCarrier.getProjectId());
        vo.setProjectName(project == null ? "" : project.getProjectName());
        vo.setFormTplId(contentCarrier.getFormTplId());
        vo.setPageKey(contentCarrier.getPageKey());
        vo.setTemplateVersion(referenceResult.getDocument().getTemplateVersion());
        vo.setFormDocument(referenceResult.getDocument());
        vo.setFormContent(writeLegacyFormContent(referenceResult.getDocument()));
        vo.setFormMeta(referenceResult.getFormMeta());
        vo.setReferenceWarnings(referenceResult.getReferenceWarnings());
        vo.setReadonlySheetTargets(referenceResult.getReadonlySheetTargets());
        return vo;
    }

    @Override
    public ProjectFormDetailVo saveFormContent(Long formId, ProjectFormSaveDto dto) {
        ProjectForm form = getForm(formId);
        if (unifiedProjectFormFacade.supports(form.getPageKey())) {
            return unifiedProjectFormFacade.save(formId, dto);
        }

        FormMetaVO formMeta = getFormTemplateMeta(form.getFormTplId());
        FormDocument document = formDocumentLegacyConverter.fromLegacy(form, resolveLegacyRequestData(dto), formMeta);
        document = formReferenceResolveService.resolve(form, null, document, null).getDocument();
        String formContent = writeLegacyFormContent(document);
        UpdateWrapper<ProjectForm> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", formId)
                .set("form_content", formContent);
        int updated = projectFormMapper.update(null, updateWrapper);
        if (updated <= 0) {
            throw new MataiException("保存失败");
        }
        return getDetailById(formId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitForm(ProjectFormSubmitDto dto) {
        ProjectForm form = getForm(dto.getId());
        if (unifiedProjectFormFacade.supports(form.getPageKey())) {
            return unifiedProjectFormFacade.submit(dto);
        }
        if (form.getReviewerId() == null || form.getReviewerName() == null || form.getReviewerName().isBlank()) {
            throw new MataiException("审核人未配置，无法提交");
        }

        if (!"草稿".equals(form.getStatus()) && !"已驳回".equals(form.getStatus())) {
            throw new MataiException("当前状态不允许提交");
        }

        LocalDateTime now = LocalDateTime.now();
        Long userId = LoginUtil.getLoginUserId();
        String submitTimeStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        FormMetaVO formMeta = getFormTemplateMeta(form.getFormTplId());
        FormDocument document = formDocumentLegacyConverter.fromLegacy(
                form,
                dto.getFormContent() == null ? new HashMap<>() : dto.getFormContent(),
                formMeta
        );
        fillLegacySubmitSignoff(form, document, formMeta, submitTimeStr);
        document = formReferenceResolveService.resolve(form, null, document, null).getDocument();

        /*
        /*
        String formContentJson = writeLegacyFormContent(document);
        projectFormMapper.update(null, new UpdateWrapper<ProjectForm>()
                .eq("id", form.getId())
                .set("form_content", formContentJson)
                .set("status", "寰呰瘎瀹?)
                .set("submit_time", now)
                .set("update_by", userId)
                .set("update_time", now));
        */

        /*
        String formContentJson = writeLegacyFormContent(document);
        projectFormMapper.update(null, new UpdateWrapper<ProjectForm>()
                .eq("id", form.getId())
                .set("form_content", formContentJson)
                .set("status", "待评审")
                .set("submit_time", now)
                .set("update_by", userId)
                .set("update_time", now));
        */

        String formContentJson = writeLegacyFormContent(document);
        projectFormMapper.update(null, new UpdateWrapper<ProjectForm>()
                .eq("id", form.getId())
                .set("form_content", formContentJson)
                .set("status", "\u5f85\u8bc4\u5ba1")
                .set("submit_time", now)
                .set("update_by", userId)
                .set("update_time", now));

        /*
        try {
            String formContentJson = writeLegacyFormContent(document);
            projectFormMapper.update(null, new UpdateWrapper<ProjectForm>()
                    .eq("id", form.getId())
                    .set("form_content", formContentJson)
                    .set("status", "待评审")
                    .set("submit_time", now)
                    .set("update_by", userId)
                    .set("update_time", now));
        } catch (JsonProcessingException e) {
            throw new MataiException("序列化表单内容失败");
        }

        }
        */

        if (form.getReviewerId() != null) {
            ReviewTask reviewTask = new ReviewTask();
            reviewTask.setId(YitIdHelper.nextId());
            reviewTask.setProjectFormId(form.getId());
            reviewTask.setRevision(form.getRevision() == null ? 1 : form.getRevision());
            reviewTask.setStatus("待评审");
            reviewTask.setReviewerId(form.getReviewerId());
            reviewTask.setReviewerName(form.getReviewerName());
            reviewTask.setDeleted(0);
            reviewTask.setCreateTime(now);
            reviewTask.setUpdateTime(now);
            reviewTask.setCreateBy(userId);
            reviewTask.setUpdateBy(userId);
            reviewTaskMapper.insert(reviewTask);
        }

        return true;
    }

    private ProjectForm getForm(Long formId) {
        ProjectForm form = projectFormMapper.selectOne(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getId, formId), false);
        if (form == null) {
            throw new MataiException("表单不存在");
        }
        return form;
    }

    private FormMetaVO getFormTemplateMeta(Long formTplId) {
        if (formTplId == null) {
            return null;
        }
        try {
            return formTplMetaService.getPreviewMeta(formTplId);
        } catch (Exception e) {
            log.warn("获取表单模板元数据失败，formTplId={}", formTplId, e);
            return null;
        }
    }

    private Map<String, Object> resolveLegacyRequestData(ProjectFormSaveDto dto) {
        if (dto == null) {
            return Collections.emptyMap();
        }
        if (dto.getFormData() != null) {
            return dto.getFormData();
        }
        if (dto.getFormContent() == null || dto.getFormContent().isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(dto.getFormContent(), new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (Exception e) {
            throw new MataiException("解析表单内容失败");
        }
    }

    private Map<String, Object> parseLegacyFormContent(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(rawJson, new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private String writeLegacyFormContent(FormDocument document) {
        try {
            return objectMapper.writeValueAsString(formDocumentLegacyConverter.toLegacy(document));
        } catch (JsonProcessingException e) {
            throw new MataiException("序列化表单内容失败");
        }
    }

    private void fillLegacySubmitSignoff(ProjectForm form,
                                         FormDocument document,
                                         FormMetaVO formMeta,
                                         String submitTimeStr) {
        try {
            if (formMeta != null && formMeta.getSections() != null) {
                for (FormMetaVO.FormSectionVO section : formMeta.getSections()) {
                    if (section.getFields() == null) {
                        continue;
                    }
                    for (FormMetaVO.FormFieldVO field : section.getFields()) {
                        if (!"signoff".equals(field.getType())) {
                            continue;
                        }
                        FormDocument.SignoffValue signoffValue = document.getSignoff()
                                .computeIfAbsent(field.getKey(), ignored -> new FormDocument.SignoffValue());
                        if ("制定".equals(field.getSignoffRole())) {
                            signoffValue.setName(form.getOwnerName() == null ? "" : form.getOwnerName());
                            signoffValue.setDate(submitTimeStr);
                        }
                        if ("审核".equals(field.getSignoffRole())) {
                            signoffValue.setName("");
                            signoffValue.setDate("");
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("旧链路提交自动填充签核字段失败，formId={}", form.getId(), e);
        }
    }

    private ProjectForm resolveFormForRevision(ProjectForm form, Integer revision) {
        if (revision == null) {
            return form;
        }
        ProjectFormSnapshot snapshot = projectFormSnapshotService.getLatestByRevision(form.getId(), revision);
        if (snapshot == null) {
            return form;
        }
        ProjectForm contentCarrier = new ProjectForm();
        contentCarrier.setId(form.getId());
        contentCarrier.setProjectId(form.getProjectId());
        contentCarrier.setProjectStageId(form.getProjectStageId());
        contentCarrier.setFormTplId(form.getFormTplId());
        contentCarrier.setFormName(form.getFormName());
        contentCarrier.setPageKey(form.getPageKey());
        contentCarrier.setFileCode(form.getFileCode());
        contentCarrier.setStatus(form.getStatus());
        contentCarrier.setRevision(snapshot.getRevision());
        contentCarrier.setOwnerId(form.getOwnerId());
        contentCarrier.setOwnerName(form.getOwnerName());
        contentCarrier.setReviewerId(form.getReviewerId());
        contentCarrier.setReviewerName(form.getReviewerName());
        contentCarrier.setDepartmentId(form.getDepartmentId());
        contentCarrier.setDepartmentName(form.getDepartmentName());
        contentCarrier.setProjectId(form.getProjectId());
        contentCarrier.setPlanCompleteDate(form.getPlanCompleteDate());
        contentCarrier.setFormContent(snapshot.getFormContent());
        return contentCarrier;
    }

    private Set<Long> getConfiguredFormTplIds(Long projectCategoryId) {
        if (projectCategoryId == null) {
            return new HashSet<>();
        }
        try {
            List<ProjectCategoryStageConfig> stageConfigs =
                    projectCategoryStageConfigMapper.selectByProjectCategoryId(projectCategoryId);
            if (CollUtil.isEmpty(stageConfigs)) {
                return new HashSet<>();
            }
            List<Long> stageConfigIds = stageConfigs.stream()
                    .map(ProjectCategoryStageConfig::getId)
                    .collect(Collectors.toList());
            List<ProjectCategoryStageFormRef> formRefs =
                    projectCategoryStageFormRefMapper.selectByStageConfigIds(stageConfigIds);
            if (CollUtil.isEmpty(formRefs)) {
                return new HashSet<>();
            }
            return formRefs.stream()
                    .map(ProjectCategoryStageFormRef::getFormTplId)
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            log.warn("获取项目分类配置表单失败，projectCategoryId={}", projectCategoryId, e);
            return new HashSet<>();
        }
    }

    private List<ProjectFormListVo.StageVo> convertStages(List<ProjectStage> stages) {
        if (CollUtil.isEmpty(stages)) {
            return new ArrayList<>();
        }
        return stages.stream().map(stage -> {
            ProjectFormListVo.StageVo vo = new ProjectFormListVo.StageVo();
            vo.setId(stage.getId());
            vo.setStageName(stage.getStageName());
            vo.setStageOrder(stage.getStageOrder());
            vo.setStatus(stage.getStatus());
            return vo;
        }).collect(Collectors.toList());
    }

    private List<ProjectFormListVo.FormVo> convertForms(List<ProjectForm> forms) {
        if (CollUtil.isEmpty(forms)) {
            return new ArrayList<>();
        }
        return forms.stream().map(form -> {
            ProjectFormListVo.FormVo vo = new ProjectFormListVo.FormVo();
            vo.setId(form.getId());
            vo.setProjectStageId(form.getProjectStageId());
            vo.setFormName(form.getFormName());
            vo.setFormTplId(form.getFormTplId());
            vo.setContentOrder(form.getContentOrder());
            vo.setStatus(form.getStatus());
            vo.setDepartmentId(form.getDepartmentId());
            vo.setDepartmentName(form.getDepartmentName());
            vo.setOwnerId(form.getOwnerId());
            vo.setOwnerName(form.getOwnerName());
            vo.setReviewerId(form.getReviewerId());
            vo.setReviewerName(form.getReviewerName());
            vo.setPlanCompleteDate(form.getPlanCompleteDate());
            vo.setArchivedTime(form.getArchivedTime() == null ? null : form.getArchivedTime().toString());
            return vo;
        }).collect(Collectors.toList());
    }
}
