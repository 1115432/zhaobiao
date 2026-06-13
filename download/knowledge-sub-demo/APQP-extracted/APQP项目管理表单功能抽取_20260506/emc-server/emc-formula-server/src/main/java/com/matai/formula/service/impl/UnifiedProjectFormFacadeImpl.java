package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.yitter.idgen.YitIdHelper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.ProjectFormMapper;
import com.matai.formula.dao.ProjectMapper;
import com.matai.formula.dao.ProjectStageMapper;
import com.matai.formula.dao.ReviewTaskMapper;
import com.matai.formula.pojo.dto.ProjectFormSaveDto;
import com.matai.formula.pojo.dto.ProjectFormSubmitDto;
import com.matai.formula.pojo.entity.Project;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ProjectFormSnapshot;
import com.matai.formula.pojo.entity.ProjectStage;
import com.matai.formula.pojo.entity.ReviewTask;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.ProjectFormDetailVo;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.IFormReferenceResolveService;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.IProjectFormSnapshotService;
import com.matai.formula.service.ITemplateRepository;
import com.matai.formula.service.IUnifiedProjectFormFacade;
import com.matai.formula.service.form.FormProcessor;
import com.matai.formula.service.form.FormProcessorRegistry;
import com.matai.formula.service.form.PageFormValidatorRegistry;
import com.matai.formula.service.reference.FormReferenceResolveResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * APQP 标准页统一门面实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UnifiedProjectFormFacadeImpl implements IUnifiedProjectFormFacade {

    private final ProjectFormMapper projectFormMapper;
    private final ProjectStageMapper projectStageMapper;
    private final ProjectMapper projectMapper;
    private final ReviewTaskMapper reviewTaskMapper;
    private final IFormTplMetaService formTplMetaService;
    private final IProjectFormSnapshotService projectFormSnapshotService;
    private final ITemplateRepository templateRepository;
    private final FormProcessorRegistry formProcessorRegistry;
    private final PageFormValidatorRegistry pageFormValidatorRegistry;
    private final IFormReferenceResolveService formReferenceResolveService;
    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(String pageKey) {
        return templateRepository.supports(pageKey) && formProcessorRegistry.get(pageKey) != null;
    }

    @Override
    public ProjectFormDetailVo load(Long formId, Integer revision) {
        ProjectForm form = getForm(formId);
        FormProcessor processor = getProcessor(form.getPageKey());
        ProjectForm contentCarrier = resolveFormForRevision(form, revision);
        FormDocument document = processor.loadDocument(contentCarrier, revision);
        FormMetaVO formMeta = formTplMetaService.getPreviewMeta(form.getFormTplId());
        FormReferenceResolveResult referenceResult = formReferenceResolveService.resolve(form, revision, document, formMeta);
        document = processor.afterReferenceResolved(form, referenceResult.getDocument());
        formMeta = referenceResult.getFormMeta();

        ProjectFormDetailVo vo = buildBaseDetail(contentCarrier);
        vo.setPageKey(form.getPageKey());
        vo.setTemplateVersion(document.getTemplateVersion());
        vo.setFormDocument(document);
        vo.setSheetView(processor.render(form, document));
        vo.setFormMeta(formMeta);
        vo.setReferenceWarnings(referenceResult.getReferenceWarnings());
        vo.setReadonlySheetTargets(referenceResult.getReadonlySheetTargets());
        try {
            vo.setFormContent(objectMapper.writeValueAsString(processor.toLegacyFormContent(document)));
        } catch (JsonProcessingException e) {
            vo.setFormContent("{}");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectFormDetailVo save(Long formId, ProjectFormSaveDto dto) {
        ProjectForm form = getForm(formId);
        FormProcessor processor = getProcessor(form.getPageKey());
        Map<String, Object> requestData = resolveRequestData(dto);
        FormDocument document = processor.normalizeForSave(form, requestData);
        document = processor.afterReferenceResolved(
                form,
                formReferenceResolveService.resolve(form, null, document, null).getDocument()
        );
        processor.validate(form, document);
        pageFormValidatorRegistry.validate(form.getPageKey(), document);
        String content = writeDocument(document);
        int updated = projectFormMapper.update(null, new LambdaUpdateWrapper<ProjectForm>()
                .set(ProjectForm::getFormContent, content)
                .set(ProjectForm::getUpdateBy, LoginUtil.getLoginUserId())
                .set(ProjectForm::getUpdateTime, LocalDateTime.now())
                .eq(ProjectForm::getId, formId));
        if (updated > 0) {
            projectFormSnapshotService.saveSnapshot(form, content, document.getTemplateVersion(), "SAVE");
        }
        if (updated <= 0) {
            throw new MataiException("保存失败");
        }
        return load(formId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submit(ProjectFormSubmitDto dto) {
        ProjectForm form = getForm(dto.getId());
        if (form.getReviewerId() == null || form.getReviewerName() == null || form.getReviewerName().isBlank()) {
            throw new MataiException("审核人未配置，无法提交");
        }
        if (!"草稿".equals(form.getStatus()) && !"已驳回".equals(form.getStatus())) {
            throw new MataiException("当前状态不允许提交");
        }
        FormProcessor processor = getProcessor(form.getPageKey());
        FormDocument document = processor.normalizeForSave(form,
                dto.getFormContent() == null ? Collections.emptyMap() : dto.getFormContent());
        fillSubmitSignoff(form, document);
        document = processor.afterReferenceResolved(
                form,
                formReferenceResolveService.resolve(form, null, document, null).getDocument()
        );
        processor.validate(form, document);
        pageFormValidatorRegistry.validate(form.getPageKey(), document);

        LocalDateTime now = LocalDateTime.now();
        int updated = projectFormMapper.update(null, new LambdaUpdateWrapper<ProjectForm>()
                .set(ProjectForm::getFormContent, writeDocument(document))
                .set(ProjectForm::getStatus, "待评审")
                .set(ProjectForm::getSubmitTime, now)
                .set(ProjectForm::getUpdateBy, LoginUtil.getLoginUserId())
                .set(ProjectForm::getUpdateTime, now)
                .eq(ProjectForm::getId, form.getId()));

        if (updated > 0 && form.getReviewerId() != null) {
            ReviewTask task = new ReviewTask();
            task.setId(YitIdHelper.nextId());
            task.setProjectFormId(form.getId());
            task.setRevision(form.getRevision() == null ? 1 : form.getRevision());
            task.setStatus("待评审");
            task.setReviewerId(form.getReviewerId());
            task.setReviewerName(form.getReviewerName());
            task.setDeleted(0);
            task.setCreateBy(LoginUtil.getLoginUserId());
            task.setUpdateBy(LoginUtil.getLoginUserId());
            task.setCreateTime(now);
            task.setUpdateTime(now);
            reviewTaskMapper.insert(task);
        }

        if (updated > 0) {
            projectFormSnapshotService.saveSnapshot(form, writeDocument(document), document.getTemplateVersion(), "SUBMIT");
        }

        return updated > 0;
    }

    private ProjectFormDetailVo buildBaseDetail(ProjectForm form) {
        ProjectStage stage = projectStageMapper.selectOne(new LambdaQueryWrapper<ProjectStage>()
                .eq(ProjectStage::getId, form.getProjectStageId()), false);
        Project project = form.getProjectId() == null ? null : projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, form.getProjectId()), false);

        ProjectFormDetailVo vo = new ProjectFormDetailVo();
        vo.setId(form.getId());
        vo.setFormName(form.getFormName());
        vo.setStageName(stage == null ? "" : stage.getStageName());
        vo.setPlanCompleteDate(form.getPlanCompleteDate());
        vo.setStatus(form.getStatus());
        vo.setDepartmentId(form.getDepartmentId());
        vo.setDepartmentName(form.getDepartmentName());
        vo.setOwnerId(form.getOwnerId());
        vo.setOwnerName(form.getOwnerName());
        vo.setReviewerId(form.getReviewerId());
        vo.setReviewerName(form.getReviewerName());
        vo.setProjectId(form.getProjectId());
        vo.setProjectName(project == null ? "" : project.getProjectName());
        vo.setFormTplId(form.getFormTplId());
        return vo;
    }

    private void fillSubmitSignoff(ProjectForm form, FormDocument document) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        document.getSignoff().forEach((key, value) -> {
            if ("drafter".equals(key)) {
                value.setName(form.getOwnerName());
                value.setDate(now);
            }
            if ("reviewer".equals(key) && value != null) {
                value.setName("");
                value.setDate("");
            }
        });
    }

    private Map<String, Object> resolveRequestData(ProjectFormSaveDto dto) {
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

    private String writeDocument(FormDocument document) {
        try {
            return objectMapper.writeValueAsString(document);
        } catch (JsonProcessingException e) {
            throw new MataiException("序列化标准化表单失败");
        }
    }

    private ProjectForm getForm(Long formId) {
        ProjectForm form = projectFormMapper.selectOne(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getId, formId), false);
        if (form == null) {
            throw new MataiException("表单不存在");
        }
        return form;
    }

    private FormProcessor getProcessor(String pageKey) {
        FormProcessor processor = formProcessorRegistry.get(pageKey);
        if (processor == null) {
            throw new MataiException("未找到标准页处理器: " + pageKey);
        }
        return processor;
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
}
