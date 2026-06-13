package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.*;
import com.matai.formula.pojo.bo.ProjectQuery;
import com.matai.formula.pojo.dto.ProjectCreateDto;
import com.matai.formula.pojo.dto.ProjectSwitchCategoryDto;
import com.matai.formula.pojo.dto.ProjectUpdateDto;
import com.matai.formula.pojo.entity.*;
import com.matai.formula.pojo.vo.*;
import com.matai.formula.service.IProjectGenerateService;
import com.matai.formula.service.IProjectService;
import com.matai.formula.util.PageUtil;
import com.matai.formula.util.ProjectCodeGenerator;
import com.matai.sso.api.client.UserClient;
import com.matai.sso.api.dto.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 项目服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements IProjectService {

    private final ProjectMapper projectMapper;
    private final ProjectStageMapper projectStageMapper;
    private final ProjectFormMapper projectFormMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final ProjectCategoryMapper projectCategoryMapper;
    private final CustomerMapper customerMapper;
    private final IProjectGenerateService projectGenerateService;
    private final ProjectCodeGenerator projectCodeGenerator;
    private final UserClient userClient;

    @Override
    public List<ProjectListVo> list(ProjectQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<ProjectListVo> voList = projectMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProjectCreateDto dto) {
        // 根据项目类型自动生成编号
        String projectCode;
        if ("基础研究类".equals(dto.getProjectType())) {
            projectCode = projectCodeGenerator.generateResearchCode(dto.getProductGroup());
        } else {
            projectCode = projectCodeGenerator.generateCustomerCode(dto.getProductGroup());
        }

        // 保存项目
        Project entity = new Project();
        entity.setProjectName(dto.getProjectName().trim());
        entity.setProjectCode(projectCode);
        entity.setProjectType(dto.getProjectType());
        entity.setProductGroup(dto.getProductGroup());
        entity.setProductCategoryId(dto.getProductCategoryId());
        entity.setProjectCategoryId(dto.getProjectCategoryId());
        entity.setCustomerId(dto.getCustomerId());
        entity.setProductModel(dto.getProductModel());
        entity.setMaterialCode(dto.getMaterialCode());
        entity.setPlanStartDate(parseYearMonth(dto.getPlanStartDate()));
        entity.setPlanEndDate(parseYearMonth(dto.getPlanEndDate()));
        entity.setStatus("进行中");
        entity.setOwnerId(dto.getOwnerId());
        entity.setOwnerName(dto.getOwnerName());
        entity.setProductDescription(dto.getProductDescription());
        entity.setRelatedResearchProjectId(dto.getRelatedResearchProjectId());
        entity.setInitialFileId(dto.getInitialFileId());
        entity.setInitialFileName(dto.getInitialFileName());

        // 获取当前登录用户名称
        String creatorName = null;
        try {
            User currentUser = userClient.info(LoginUtil.getLoginUserId());
            if (currentUser != null) {
                creatorName = currentUser.getUserName();
            }
        } catch (Exception e) {
            log.warn("获取当前用户信息失败", e);
        }
        entity.setCreatorName(creatorName);
        entity.setCreateBy(LoginUtil.getLoginUserId());
        entity.setUpdateBy(LoginUtil.getLoginUserId());
        projectMapper.insert(entity);

        // 客户类项目生成阶段实例与表单实例清单，基础研究类不生成
        if (!"基础研究类".equals(dto.getProjectType())) {
            projectGenerateService.generateProjectStagesAndForms(entity);
        }

        return entity.getId();
    }

    @Override
    public ProjectDetailVo detail(Long id) {
        // 查询项目基本信息
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, id), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }

        ProjectDetailVo vo = new ProjectDetailVo();
        vo.setId(project.getId());
        vo.setProjectName(project.getProjectName());
        vo.setProjectCode(project.getProjectCode());
        vo.setProductCategoryId(project.getProductCategoryId());
        vo.setProjectCategoryId(project.getProjectCategoryId());
        vo.setProjectType(project.getProjectType());
        vo.setProductGroup(project.getProductGroup());
        vo.setCustomerId(project.getCustomerId());
        vo.setProductModel(project.getProductModel());
        vo.setMaterialCode(project.getMaterialCode());
        vo.setPlanStartDate(project.getPlanStartDate());
        vo.setPlanEndDate(project.getPlanEndDate());
        vo.setStatus(project.getStatus());
        vo.setCurrentStageName(project.getCurrentStageName());
        vo.setCurrentStageDeadline(project.getCurrentStageDeadline());
        vo.setOwnerId(project.getOwnerId());
        vo.setOwnerName(project.getOwnerName());
        vo.setProductDescription(project.getProductDescription());
        vo.setRelatedResearchProjectId(project.getRelatedResearchProjectId());
        vo.setInitialFileId(project.getInitialFileId());
        vo.setCreateTime(project.getCreateTime());
        vo.setUpdateTime(project.getUpdateTime());

        // 查询产品分类名称
        if (project.getProductCategoryId() != null) {
            try {
                ProductCategory productCategory = productCategoryMapper.selectOne(
                        new LambdaQueryWrapper<ProductCategory>()
                                .eq(ProductCategory::getId, project.getProductCategoryId()), false);
                if (productCategory != null) {
                    vo.setProductCategoryName(productCategory.getCategoryName());
                }
            } catch (Exception e) {
                log.warn("查询产品分类失败，id: {}", project.getProductCategoryId(), e);
            }
        }

        // 查询项目分类名称
        if (project.getProjectCategoryId() != null) {
            try {
                ProjectCategory projectCategory = projectCategoryMapper.selectOne(
                        new LambdaQueryWrapper<ProjectCategory>()
                                .eq(ProjectCategory::getId, project.getProjectCategoryId()), false);
                if (projectCategory != null) {
                    vo.setProjectCategoryName(projectCategory.getCategoryName());
                }
            } catch (Exception e) {
                log.warn("查询项目分类失败，id: {}", project.getProjectCategoryId(), e);
            }
        }

        // 查询客户信息
        if (project.getCustomerId() != null) {
            try {
                Customer customer = customerMapper.selectOne(
                        new LambdaQueryWrapper<Customer>()
                                .eq(Customer::getId, project.getCustomerId()), false);
                if (customer != null) {
                    vo.setCustomerCode(customer.getCode());
                    vo.setCustomerName(customer.getName());
                }
            } catch (Exception e) {
                log.warn("查询客户信息失败，id: {}", project.getCustomerId(), e);
            }
        }

        // 查询关联基础研究项目名称
        if (project.getRelatedResearchProjectId() != null) {
            try {
                Project researchProject = projectMapper.selectOne(
                        new LambdaQueryWrapper<Project>()
                                .select(Project::getProjectName)
                                .eq(Project::getId, project.getRelatedResearchProjectId()), false);
                if (researchProject != null) {
                    vo.setRelatedResearchProjectName(researchProject.getProjectName());
                }
            } catch (Exception e) {
                log.warn("查询关联基础研究项目失败，id: {}", project.getRelatedResearchProjectId(), e);
            }
        }

        // 设置关联初始文件名称（直接从数据库字段读取）
        vo.setInitialFileName(project.getInitialFileName());

        // 查询阶段清单
        List<ProjectStageVo> stages = projectStageMapper.listByProjectId(id);
        vo.setStages(stages);

        // 查询表单清单
        List<ProjectFormListVo> forms = projectFormMapper.listByProjectId(id);
        vo.setForms(forms);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean switchCategory(ProjectSwitchCategoryDto dto) {
        Long projectId = dto.getProjectId();
        Long newProductCategoryId = dto.getNewProductCategoryId();

        // 校验项目存在
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }

        // 更新产品分类
        projectMapper.update(new LambdaUpdateWrapper<Project>()
                .set(Project::getProductCategoryId, newProductCategoryId)
                .set(Project::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(Project::getId, projectId));

        // 补齐新产品分类的表单实例
        projectGenerateService.supplementFormsForNewCategory(projectId, newProductCategoryId);

        log.info("项目[{}]切换产品分类为[{}]，原因：{}", projectId, newProductCategoryId, dto.getSwitchReason());

        return true;
    }

    /**
     * 将年-月格式的字符串转换为LocalDate（月初第一天）
     *
     * @param yearMonth 年-月格式字符串，如"2026-01"
     * @return LocalDate对象，如果输入为空则返回null
     */
    private LocalDate parseYearMonth(String yearMonth) {
        if (yearMonth == null || yearMonth.isEmpty()) {
            return null;
        }
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        return ym.atDay(1);
    }

    @Override
    public ProjectStatisticsVo getStatistics(Long projectId) {
        // 校验项目存在
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }

        ProjectStatisticsVo vo = new ProjectStatisticsVo();

        // 统计已完成任务数
        Integer completedCount = projectFormMapper.countCompletedTasks(projectId);
        vo.setCompletedCount(completedCount != null ? completedCount : 0);

        // 统计总任务数
        Integer totalCount = projectFormMapper.countTotalTasks(projectId);
        vo.setTotalCount(totalCount != null ? totalCount : 0);

        // 统计延期任务数
        Integer delayedCount = projectFormMapper.countDelayedTasks(projectId);
        vo.setDelayedCount(delayedCount != null ? delayedCount : 0);

        // 计算当前阶段：找到第一个状态不是"已完成"的阶段
        List<ProjectStageVo> stages = projectStageMapper.listByProjectId(projectId);
        if (CollectionUtil.isNotEmpty(stages)) {
            ProjectStageVo currentStage = null;
            for (ProjectStageVo stage : stages) {
                if (!"已完成".equals(stage.getStatus())) {
                    currentStage = stage;
                    break;
                }
            }
            if (currentStage != null) {
                vo.setCurrentStageName(currentStage.getStageName());
                // 计算当前阶段截止日期：取当前阶段下所有任务的最大计划完成时间
                LocalDate maxPlanCompleteDate = projectFormMapper.getMaxPlanCompleteDateByStage(projectId, currentStage.getId());
                vo.setCurrentStageDeadline(maxPlanCompleteDate);
            } else {
                vo.setCurrentStageName("已结束");
            }
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateProject(ProjectUpdateDto dto) {
        Long projectId = dto.getId();

        // 校验项目存在
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getId, projectId), false);
        if (project == null) {
            throw new MataiException("项目不存在");
        }

        // 校验状态变更：切换为"已完成"时，必须校验所有任务都已完成
        if ("已完成".equals(dto.getStatus()) && !"已完成".equals(project.getStatus())) {
            Integer totalCount = projectFormMapper.countTotalTasks(projectId);
            Integer completedCount = projectFormMapper.countCompletedTasks(projectId);
            if (totalCount != null && completedCount != null && !totalCount.equals(completedCount)) {
                throw new MataiException("项目内容存在未完成情况，暂不支持将项目状态变更为已完成");
            }
        }

        // 获取负责人姓名
        String ownerName = dto.getOwnerName();
        if (ownerName == null || ownerName.isEmpty()) {
            try {
                User owner = userClient.info(dto.getOwnerId());
                if (owner != null) {
                    ownerName = owner.getUserName();
                }
            } catch (Exception e) {
                log.warn("获取负责人信息失败，ownerId: {}", dto.getOwnerId(), e);
            }
        }

        // 更新项目信息（编号不可修改，不更新projectCode）
        LambdaUpdateWrapper<Project> updateWrapper = new LambdaUpdateWrapper<Project>()
                .set(Project::getProjectName, dto.getProjectName().trim())
                .set(Project::getProductGroup, dto.getProductGroup())
                .set(Project::getProjectType, dto.getProjectType())
                .set(Project::getProductModel, dto.getProductModel())
                .set(Project::getStatus, dto.getStatus())
                .set(Project::getOwnerId, dto.getOwnerId())
                .set(Project::getOwnerName, ownerName)
                .set(Project::getProductDescription, dto.getProductDescription())
                .set(Project::getRelatedResearchProjectId, dto.getRelatedResearchProjectId())
                .set(Project::getInitialFileId, dto.getInitialFileId())
                .set(Project::getInitialFileName, dto.getInitialFileName())
                .set(Project::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(Project::getId, projectId);

        // 客户类专有字段（条件更新）
        updateWrapper
                .set(dto.getCustomerId() != null, Project::getCustomerId, dto.getCustomerId())
                .set(dto.getProductCategoryId() != null, Project::getProductCategoryId, dto.getProductCategoryId())
                .set(dto.getProjectCategoryId() != null, Project::getProjectCategoryId, dto.getProjectCategoryId())
                .set(dto.getPlanStartDate() != null, Project::getPlanStartDate, parseYearMonth(dto.getPlanStartDate()))
                .set(dto.getPlanEndDate() != null, Project::getPlanEndDate, parseYearMonth(dto.getPlanEndDate()));

        projectMapper.update(updateWrapper);

        log.info("项目[{}]信息更新成功", projectId);

        return true;
    }
}
