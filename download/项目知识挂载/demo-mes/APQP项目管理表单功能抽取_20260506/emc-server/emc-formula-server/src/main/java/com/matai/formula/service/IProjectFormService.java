package com.matai.formula.service;

import com.matai.formula.pojo.dto.ProjectFormSaveDto;
import com.matai.formula.pojo.dto.ProjectFormSubmitDto;
import com.matai.formula.pojo.vo.ProjectFormDetailVo;
import com.matai.formula.pojo.vo.ProjectFormListVo;

/**
 * 项目表单服务接口
 *
 * @author AI
 * @date 2026-01-30
 */
public interface IProjectFormService {
    
    /**
     * 获取项目表单列表（已根据项目分类配置过滤）
     *
     * @param projectId 项目ID
     * @return 项目表单列表
     */
    ProjectFormListVo listByProjectId(Long projectId);
    
    /**
     * 获取表单详情
     *
     * @param formId 表单实例ID
     * @return 表单详情
     */
    ProjectFormDetailVo getDetailById(Long formId);

    /**
     * 按修订版本获取表单详情
     *
     * @param formId 表单实例ID
     * @param revision 修订版本，可为空
     * @return 表单详情
     */
    ProjectFormDetailVo getDetailById(Long formId, Integer revision);
    
    /**
     * 保存表单内容
     *
     * @param formId 表单实例ID
     * @return 是否保存成功
     */
    ProjectFormDetailVo saveFormContent(Long formId, ProjectFormSaveDto dto);

    /**
     * 提交表单（保存内容 + 更新状态 + 自动填充签核字段 + 创建评审任务）
     *
     * @param dto 提交DTO
     * @return 是否提交成功
     */
    boolean submitForm(ProjectFormSubmitDto dto);
}

