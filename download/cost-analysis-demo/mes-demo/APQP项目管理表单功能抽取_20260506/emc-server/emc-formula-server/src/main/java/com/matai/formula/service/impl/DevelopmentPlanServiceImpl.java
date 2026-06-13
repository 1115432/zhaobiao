package com.matai.formula.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.*;
import com.matai.formula.pojo.dto.DevelopmentPlanItemDto;
import com.matai.formula.pojo.dto.DevelopmentPlanSaveDto;
import com.matai.formula.pojo.entity.*;
import com.matai.formula.pojo.vo.DevelopmentPlanVo;
import com.matai.formula.pojo.vo.ImportResultVo;
import com.matai.formula.service.IDevelopmentPlanService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 开发计划服务实现类
 *
 * @author AI
 * @date 2026-01-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DevelopmentPlanServiceImpl implements IDevelopmentPlanService {

    private final ProjectMapper projectMapper;
    private final ProjectStageMapper projectStageMapper;
    private final ProjectFormMapper projectFormMapper;
    private final ProjectCategoryStageConfigMapper projectCategoryStageConfigMapper;
    private final ProjectCategoryStageFormRefMapper projectCategoryStageFormRefMapper;

    @Override
    public List<DevelopmentPlanVo> listByProjectId(Long projectId) {
        // 校验项目存在
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }

        // 查询项目阶段实例
        List<ProjectStage> stages = projectStageMapper.selectList(new LambdaQueryWrapper<ProjectStage>()
                .eq(ProjectStage::getProjectId, projectId)
                .orderByAsc(ProjectStage::getStageOrder));

        if (CollUtil.isEmpty(stages)) {
            return new ArrayList<>();
        }

        // 构建阶段ID到阶段信息的映射
        Map<Long, ProjectStage> stageMap = stages.stream()
                .collect(Collectors.toMap(ProjectStage::getId, s -> s));

        // 查询项目表单实例
        List<ProjectForm> forms = projectFormMapper.selectList(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getProjectId, projectId));

        if (CollUtil.isEmpty(forms)) {
            return new ArrayList<>();
        }

        // 获取项目分类配置中定义的表单模板ID集合（用于过滤）
        Set<Long> configuredFormTplIds = getConfiguredFormTplIds(project.getProjectCategoryId());

        // 组装开发计划VO列表（只包含项目分类配置中定义的表单）
        List<DevelopmentPlanVo> result = new ArrayList<>();
        for (ProjectForm form : forms) {
            ProjectStage stage = stageMap.get(form.getProjectStageId());
            if (stage == null) {
                continue;
            }

            // 只包含项目分类配置中定义的表单
            if (configuredFormTplIds.isEmpty() || configuredFormTplIds.contains(form.getFormTplId())) {
                DevelopmentPlanVo vo = getDevelopmentPlanVo(form, stage);
                result.add(vo);
            }
        }

        // 按阶段排序、内容序号排序
        result.sort(Comparator.comparing(DevelopmentPlanVo::getStageOrder)
                .thenComparing(DevelopmentPlanVo::getContentOrder));

        // 重新计算全局序号（从1开始递增，跨阶段连续编号）
        for (int i = 0; i < result.size(); i++) {
            result.get(i).setContentOrder(i + 1);
        }

        return result;
    }

    private @NonNull DevelopmentPlanVo getDevelopmentPlanVo(ProjectForm form, ProjectStage stage) {
        DevelopmentPlanVo vo = new DevelopmentPlanVo();
        vo.setFormId(form.getId());
        // 简化阶段名称：只显示"第X阶段"（使用中文数字）
        Integer order = stage.getStageOrder();
        vo.setStageName("第" + toChineseNumber(order != null ? order : 1) + "阶段");
        vo.setStageOrder(order != null ? order : 1);
        vo.setContentOrder(form.getContentOrder() != null ? form.getContentOrder() : 0);
        vo.setContentName(form.getFormName());
        vo.setDepartmentId(form.getDepartmentId());
        vo.setDepartmentName(form.getDepartmentName());
        vo.setOwnerId(form.getOwnerId());
        vo.setOwnerName(form.getOwnerName());
        vo.setReviewerId(form.getReviewerId());
        vo.setReviewerName(form.getReviewerName());
        vo.setPlanCompleteDate(form.getPlanCompleteDate());
        return vo;
    }

    /**
     * 获取项目分类配置中定义的表单模板ID集合
     * 
     * @param projectCategoryId 项目分类ID
     * @return 表单模板ID集合，如果项目分类ID为空或查询失败则返回空集合
     */
    private Set<Long> getConfiguredFormTplIds(Long projectCategoryId) {
        if (projectCategoryId == null) {
            return new HashSet<>();
        }

        try {
            // 查询项目分类的阶段配置
            List<ProjectCategoryStageConfig> stageConfigs = 
                projectCategoryStageConfigMapper.selectByProjectCategoryId(projectCategoryId);
            
            if (CollUtil.isEmpty(stageConfigs)) {
                return new HashSet<>();
            }

            // 提取阶段配置ID列表
            List<Long> stageConfigIds = stageConfigs.stream()
                    .map(ProjectCategoryStageConfig::getId)
                    .collect(Collectors.toList());

            // 查询阶段关联的表单模板
            List<ProjectCategoryStageFormRef> formRefs = 
                projectCategoryStageFormRefMapper.selectByStageConfigIds(stageConfigIds);
            
            if (CollUtil.isEmpty(formRefs)) {
                return new HashSet<>();
            }

            // 提取表单模板ID集合
            return formRefs.stream()
                    .map(ProjectCategoryStageFormRef::getFormTplId)
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            log.warn("获取项目分类配置的表单模板ID失败，项目分类ID：{}", projectCategoryId, e);
            return new HashSet<>();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean save(DevelopmentPlanSaveDto dto) {
        Long projectId = dto.getProjectId();

        // 校验项目存在且状态为进行中
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }
        if (!"进行中".equals(project.getStatus())) {
            throw new MataiException("项目状态不是进行中，无法修改开发计划");
        }

        List<DevelopmentPlanItemDto> items = dto.getItems();
        if (CollUtil.isEmpty(items)) {
            return true;
        }

        Long userId = LoginUtil.getLoginUserId();
        LocalDateTime now = LocalDateTime.now();

        // 批量更新表单实例
        for (DevelopmentPlanItemDto item : items) {
            projectFormMapper.update(null, new LambdaUpdateWrapper<ProjectForm>()
                    .set(ProjectForm::getDepartmentId, item.getDepartmentId())
                    .set(ProjectForm::getDepartmentName, item.getDepartmentName())
                    .set(ProjectForm::getOwnerId, item.getOwnerId())
                    .set(ProjectForm::getOwnerName, item.getOwnerName())
                    .set(ProjectForm::getReviewerId, item.getReviewerId())
                    .set(ProjectForm::getReviewerName, item.getReviewerName())
                    .set(ProjectForm::getPlanCompleteDate, item.getPlanCompleteDate())
                    .set(ProjectForm::getUpdateBy, userId)
                    .set(ProjectForm::getUpdateTime, now)
                    .eq(ProjectForm::getId, item.getFormId()));
        }

        // 更新阶段计划结束日期（取阶段内最大计划完成时间）
        updateStagePlanEndDates(projectId);

        // 更新项目当前阶段截止日期
        updateProjectCurrentStageDeadline(projectId);

        log.info("保存开发计划成功，项目ID：{}，计划项数量：{}", projectId, items.size());
        return true;
    }

    @Override
    public byte[] generateTemplate(Long projectId) {
        // 校验项目存在
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }

        // 获取项目的开发计划列表（已包含阶段和表单信息）
        List<DevelopmentPlanVo> planList = listByProjectId(projectId);
        
        if (CollUtil.isEmpty(planList)) {
            throw new MataiException("项目暂无阶段和表单数据，无法生成模板");
        }

        // 创建Excel
        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.renameSheet("开发计划");

        // 写入表头
        writer.writeRow(CollUtil.newArrayList("序号", "阶段", "内容", "责任部门", "责任人", "审核人", "计划完成时间"));

        // 写入数据（预填充序号、阶段、内容，其他字段留空供用户填写）
        for (DevelopmentPlanVo vo : planList) {
            writer.writeRow(CollUtil.newArrayList(
                    vo.getContentOrder(),
                    vo.getStageName(),
                    vo.getContentName(),
                    vo.getDepartmentName() != null ? vo.getDepartmentName() : "",
                    vo.getOwnerName() != null ? vo.getOwnerName() : "",
                    vo.getReviewerName() != null ? vo.getReviewerName() : "",
                    vo.getPlanCompleteDate() != null ? vo.getPlanCompleteDate().toString() : ""
            ), false);
        }

        // 设置列宽
        writer.setColumnWidth(0, 8);   // 序号
        writer.setColumnWidth(1, 15);  // 阶段
        writer.setColumnWidth(2, 30);  // 内容
        writer.setColumnWidth(3, 15);  // 责任部门
        writer.setColumnWidth(4, 12);  // 责任人
        writer.setColumnWidth(5, 12);  // 审核人
        writer.setColumnWidth(6, 15);  // 计划完成时间

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writer.flush(out, true);
        writer.close();

        return out.toByteArray();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultVo importPlan(Long projectId, MultipartFile file) {
        // 校验项目存在且状态为进行中
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }
        if (!"进行中".equals(project.getStatus())) {
            throw new MataiException("项目状态不是进行中，无法导入开发计划");
        }

        // 查询项目的所有表单实例
        List<ProjectForm> existingForms = projectFormMapper.selectList(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getProjectId, projectId));
        
        if (CollUtil.isEmpty(existingForms)) {
            throw new MataiException("项目暂无表单数据，无法导入开发计划");
        }

        // 构建序号到表单的映射
        Map<Integer, ProjectForm> contentOrderToFormMap = existingForms.stream()
                .filter(f -> f.getContentOrder() != null)
                .collect(Collectors.toMap(ProjectForm::getContentOrder, f -> f, (a, b) -> a));

        int successCount = 0;
        int failCount = 0;
        List<String> failReasons = new ArrayList<>();

        try {
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());
            List<List<Object>> rows = reader.read(1); // 跳过表头

            Long userId = LoginUtil.getLoginUserId();
            LocalDateTime now = LocalDateTime.now();

            for (int i = 0; i < rows.size(); i++) {
                List<Object> row = rows.get(i);
                int rowNum = i + 2; // Excel行号（从2开始，1是表头）

                try {
                    if (row.size() < 3) {
                        failCount++;
                        failReasons.add("第" + rowNum + "行：数据列数不足");
                        continue;
                    }

                    // 解析序号
                    Integer contentOrder = null;
                    if (row.get(0) != null) {
                        try {
                            String orderStr = row.get(0).toString().trim();
                            contentOrder = Integer.parseInt(orderStr);
                        } catch (NumberFormatException e) {
                            failCount++;
                            failReasons.add("第" + rowNum + "行：序号格式错误");
                            continue;
                        }
                    }

                    if (contentOrder == null) {
                        failCount++;
                        failReasons.add("第" + rowNum + "行：序号为空");
                        continue;
                    }

                    // 根据序号查找对应的表单实例
                    ProjectForm form = contentOrderToFormMap.get(contentOrder);
                    if (form == null) {
                        failCount++;
                        failReasons.add("第" + rowNum + "行：未找到序号为" + contentOrder + "的表单");
                        continue;
                    }

                    // 解析数据
                    String departmentName = row.size() > 3 && row.get(3) != null ? row.get(3).toString().trim() : null;
                    String ownerName = row.size() > 4 && row.get(4) != null ? row.get(4).toString().trim() : null;
                    String reviewerName = row.size() > 5 && row.get(5) != null ? row.get(5).toString().trim() : null;
                    String planDateStr = row.size() > 6 && row.get(6) != null ? row.get(6).toString().trim() : null;

                    LocalDate planCompleteDate = null;
                    if (planDateStr != null && !planDateStr.isEmpty()) {
                        planCompleteDate = parseDateFlexible(planDateStr, rowNum);
                    }

                    // 更新表单实例
                    projectFormMapper.update(null, new LambdaUpdateWrapper<ProjectForm>()
                            .set(ProjectForm::getDepartmentName, departmentName)
                            .set(ProjectForm::getOwnerName, ownerName)
                            .set(ProjectForm::getReviewerName, reviewerName)
                            .set(ProjectForm::getPlanCompleteDate, planCompleteDate)
                            .set(ProjectForm::getUpdateBy, userId)
                            .set(ProjectForm::getUpdateTime, now)
                            .eq(ProjectForm::getId, form.getId()));

                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    failReasons.add("第" + rowNum + "行：处理异常[" + e.getMessage() + "]");
                    log.error("导入开发计划第{}行异常", rowNum, e);
                }
            }

            reader.close();
        } catch (IOException e) {
            throw new MataiException("读取Excel文件失败：" + e.getMessage());
        }

        // 更新阶段计划结束日期
        updateStagePlanEndDates(projectId);

        // 更新项目当前阶段截止日期
        updateProjectCurrentStageDeadline(projectId);

        log.info("导入开发计划完成，项目ID：{}，成功：{}，失败：{}", projectId, successCount, failCount);
        return new ImportResultVo(successCount, failCount, failReasons);
    }

    /**
     * 更新阶段计划结束日期（取阶段内最大计划完成时间）
     */
    private void updateStagePlanEndDates(Long projectId) {
        // 查询项目阶段实例
        List<ProjectStage> stages = projectStageMapper.selectList(new LambdaQueryWrapper<ProjectStage>()
                .eq(ProjectStage::getProjectId, projectId));

        if (CollUtil.isEmpty(stages)) {
            return;
        }

        // 查询项目表单实例
        List<ProjectForm> forms = projectFormMapper.selectList(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getProjectId, projectId));

        // 按阶段分组，取最大计划完成时间
        Map<Long, LocalDate> stageMaxDateMap = forms.stream()
                .filter(f -> f.getPlanCompleteDate() != null)
                .collect(Collectors.groupingBy(
                        ProjectForm::getProjectStageId,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparing(ProjectForm::getPlanCompleteDate)),
                                opt -> opt.map(ProjectForm::getPlanCompleteDate).orElse(null)
                        )
                ));

        Long userId = LoginUtil.getLoginUserId();
        LocalDateTime now = LocalDateTime.now();

        // 更新阶段计划结束日期
        for (ProjectStage stage : stages) {
            LocalDate maxDate = stageMaxDateMap.get(stage.getId());
            projectStageMapper.update(null, new LambdaUpdateWrapper<ProjectStage>()
                    .set(ProjectStage::getPlanEndDate, maxDate)
                    .set(ProjectStage::getUpdateBy, userId)
                    .set(ProjectStage::getUpdateTime, now)
                    .eq(ProjectStage::getId, stage.getId()));
        }
    }

    /**
     * 更新项目当前阶段截止日期
     */
    private void updateProjectCurrentStageDeadline(Long projectId) {
        // 查询项目阶段实例，找到当前阶段（最靠前的未完成阶段）
        List<ProjectStage> stages = projectStageMapper.selectList(new LambdaQueryWrapper<ProjectStage>()
                .eq(ProjectStage::getProjectId, projectId)
                .orderByAsc(ProjectStage::getStageOrder));

        if (CollUtil.isEmpty(stages)) {
            return;
        }

        // 找到当前阶段
        ProjectStage currentStage = null;
        for (ProjectStage stage : stages) {
            if (!"已完成".equals(stage.getStatus())) {
                currentStage = stage;
                break;
            }
        }

        Long userId = LoginUtil.getLoginUserId();
        LocalDateTime now = LocalDateTime.now();

        if (currentStage != null) {
            // 更新项目当前阶段名称和截止日期
            projectMapper.update(null, new LambdaUpdateWrapper<Project>()
                    .set(Project::getCurrentStageName, currentStage.getStageName())
                    .set(Project::getCurrentStageDeadline, currentStage.getPlanEndDate())
                    .set(Project::getUpdateBy, userId)
                    .set(Project::getUpdateTime, now)
                    .eq(Project::getId, projectId));
        } else {
            // 所有阶段已完成
            projectMapper.update(null, new LambdaUpdateWrapper<Project>()
                    .set(Project::getCurrentStageName, "结束")
                    .set(Project::getCurrentStageDeadline, null)
                    .set(Project::getUpdateBy, userId)
                    .set(Project::getUpdateTime, now)
                    .eq(Project::getId, projectId));
        }
    }

    /**
     * 将数字转换为中文数字
     */
    private String toChineseNumber(int num) {
        String[] chineseNumbers = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"};
        if (num >= 0 && num <= 10) {
            return chineseNumbers[num];
        } else if (num > 10 && num < 20) {
            return "十" + chineseNumbers[num % 10];
        } else if (num >= 20 && num < 100) {
            return chineseNumbers[num / 10] + "十" + (num % 10 == 0 ? "" : chineseNumbers[num % 10]);
        }
        return String.valueOf(num);
    }

    /**
     * 灵活解析日期字符串，支持多种格式
     */
    private LocalDate parseDateFlexible(String dateStr, int rowNum) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        
        // 尝试多种日期格式
        String[] patterns = {
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "M/d/yyyy",
            "MM/dd/yyyy",
            "d/M/yyyy",
            "dd/MM/yyyy"
        };
        
        // 如果包含时间部分，先截取日期部分
        if (dateStr.contains(" ")) {
            dateStr = dateStr.split(" ")[0];
        }
        
        for (String pattern : patterns) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
            }
        }
        
        // 尝试解析短年份格式 M/d/yy（如 1/1/26 -> 2026-01-01）
        try {
            String[] parts = dateStr.split("/");
            if (parts.length == 3) {
                int month = Integer.parseInt(parts[0]);
                int day = Integer.parseInt(parts[1]);
                int year = Integer.parseInt(parts[2]);
                // 如果年份是两位数，假设是2000年代
                if (year < 100) {
                    year += 2000;
                }
                return LocalDate.of(year, month, day);
            }
        } catch (Exception ignored) {
        }
        
        // 尝试解析 d-M-yy 或 d-M-yyyy 格式
        try {
            String[] parts = dateStr.split("-");
            if (parts.length == 3) {
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int year = Integer.parseInt(parts[2]);
                if (year < 100) {
                    year += 2000;
                }
                return LocalDate.of(year, month, day);
            }
        } catch (Exception ignored) {
        }
        
        log.warn("第{}行：计划完成时间格式无法解析[{}]，将设置为空", rowNum, dateStr);
        return null;
    }
}
