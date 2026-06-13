package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.ProjectFormMapper;
import com.matai.formula.dao.ReviewTaskMapper;
import com.matai.formula.pojo.dto.ReviewHandleDto;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ReviewTask;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.IProjectFormSnapshotService;
import com.matai.formula.service.IReviewService;
import com.matai.formula.service.IUnifiedProjectFormFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评审服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements IReviewService {

    private final ReviewTaskMapper reviewTaskMapper;
    private final ProjectFormMapper projectFormMapper;
    private final IFormTplMetaService formTplMetaService;
    private final IProjectFormSnapshotService projectFormSnapshotService;
    private final IUnifiedProjectFormFacade unifiedProjectFormFacade;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean handle(ReviewHandleDto dto) {
        ReviewTask reviewTask = reviewTaskMapper.selectOne(new LambdaQueryWrapper<ReviewTask>()
                .eq(ReviewTask::getId, dto.getReviewTaskId()), false);
        if (reviewTask == null) {
            throw new MataiException("评审任务不存在");
        }
        if (!"待评审".equals(reviewTask.getStatus())) {
            throw new MataiException("评审任务已处理");
        }

        String newStatus = "通过".equals(dto.getConclusion()) ? "通过" : "驳回";
        reviewTaskMapper.update(null, new LambdaUpdateWrapper<ReviewTask>()
                .set(ReviewTask::getStatus, newStatus)
                .set(ReviewTask::getConclusion, dto.getConclusion())
                .set(ReviewTask::getOpinion, dto.getOpinion())
                .set(ReviewTask::getReviewerId, LoginUtil.getLoginUserId())
                .set(ReviewTask::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(ReviewTask::getId, reviewTask.getId()));

        String formStatus = "通过".equals(dto.getConclusion()) ? "已通过" : "已驳回";
        projectFormMapper.update(null, new LambdaUpdateWrapper<ProjectForm>()
                .set(ProjectForm::getStatus, formStatus)
                .set(ProjectForm::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(ProjectForm::getId, reviewTask.getProjectFormId()));

        if ("通过".equals(dto.getConclusion())) {
            autoFillReviewerInfo(reviewTask.getProjectFormId());
        }

        return true;
    }

    @Override
    public Long getPendingTaskId(Long projectFormId, Integer revision) {
        if (projectFormId == null || revision == null) {
            return null;
        }
        ReviewTask task = reviewTaskMapper.getPendingTask(projectFormId, revision);
        return task == null ? null : task.getId();
    }

    private void autoFillReviewerInfo(Long projectFormId) {
        try {
            ProjectForm form = projectFormMapper.selectOne(new LambdaQueryWrapper<ProjectForm>()
                    .eq(ProjectForm::getId, projectFormId), false);
            if (form == null || form.getFormContent() == null) {
                return;
            }

            List<ReviewTask> allTasks = reviewTaskMapper.listByProjectFormId(projectFormId);
            if (allTasks == null || allTasks.isEmpty()) {
                return;
            }

            List<String> approvedNames = allTasks.stream()
                    .filter(task -> "通过".equals(task.getStatus()) && task.getReviewerName() != null)
                    .map(ReviewTask::getReviewerName)
                    .collect(Collectors.toList());

            boolean allApproved = allTasks.stream().allMatch(task -> "通过".equals(task.getStatus()));
            String reviewerNames = String.join(",", approvedNames);
            String reviewerDate = allApproved
                    ? LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    : "";

            if (unifiedProjectFormFacade.supports(form.getPageKey())) {
                FormDocument document = objectMapper.readValue(form.getFormContent(), FormDocument.class);
                FormDocument.SignoffValue reviewer = document.getSignoff()
                        .computeIfAbsent("reviewer", ignored -> new FormDocument.SignoffValue());
                reviewer.setName(reviewerNames);
                reviewer.setDate(reviewerDate);
                String content = objectMapper.writeValueAsString(document);
                projectFormMapper.update(null, new LambdaUpdateWrapper<ProjectForm>()
                        .set(ProjectForm::getFormContent, content)
                        .eq(ProjectForm::getId, projectFormId));
                projectFormSnapshotService.saveSnapshot(form, content, document.getTemplateVersion(), "REVIEW");
                return;
            }

            Map<String, Object> contentMap = objectMapper.readValue(form.getFormContent(),
                    new TypeReference<Map<String, Object>>() {});
            FormMetaVO formMeta = formTplMetaService.getPreviewMeta(form.getFormTplId());
            if (formMeta != null && formMeta.getSections() != null) {
                for (FormMetaVO.FormSectionVO section : formMeta.getSections()) {
                    if (section.getFields() == null) {
                        continue;
                    }
                    for (FormMetaVO.FormFieldVO field : section.getFields()) {
                        if ("signoff".equals(field.getType()) && "审核".equals(field.getSignoffRole())) {
                            contentMap.put(field.getKey() + "_name", reviewerNames);
                            contentMap.put(field.getKey() + "_date", reviewerDate);
                        }
                    }
                }
            }
            String content = objectMapper.writeValueAsString(contentMap);
            projectFormMapper.update(null, new LambdaUpdateWrapper<ProjectForm>()
                    .set(ProjectForm::getFormContent, content)
                    .eq(ProjectForm::getId, projectFormId));
            FormMetaVO meta = formTplMetaService.getPreviewMeta(form.getFormTplId());
            projectFormSnapshotService.saveSnapshot(form, content, meta == null ? null : meta.getTplVersion(), "REVIEW");
        } catch (Exception e) {
            log.warn("自动回填审核人失败，projectFormId={}", projectFormId, e);
        }
    }
}
