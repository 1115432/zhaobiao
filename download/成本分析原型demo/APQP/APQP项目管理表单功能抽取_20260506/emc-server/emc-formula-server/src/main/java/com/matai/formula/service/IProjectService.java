package com.matai.formula.service;

import com.matai.formula.pojo.bo.ProjectQuery;
import com.matai.formula.pojo.dto.ProjectCreateDto;
import com.matai.formula.pojo.dto.ProjectSwitchCategoryDto;
import com.matai.formula.pojo.dto.ProjectUpdateDto;
import com.matai.formula.pojo.vo.ProjectDetailVo;
import com.matai.formula.pojo.vo.ProjectListVo;
import com.matai.formula.pojo.vo.ProjectStatisticsVo;

import java.util.List;

/**
 * 项目服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IProjectService {

    /**
     * 分页查询项目列表
     *
     * @param query 查询条件
     * @return 项目列表
     */
    List<ProjectListVo> list(ProjectQuery query);

    /**
     * 创建项目
     *
     * @param dto 创建参数
     * @return 新建的项目ID
     */
    Long create(ProjectCreateDto dto);

    /**
     * 获取项目详情
     *
     * @param id 项目ID
     * @return 项目详情
     */
    ProjectDetailVo detail(Long id);

    /**
     * 切换产品分类
     *
     * @param dto 切换参数
     * @return 是否成功
     */
    Boolean switchCategory(ProjectSwitchCategoryDto dto);

    /**
     * 获取项目统计信息
     *
     * @param projectId 项目ID
     * @return 统计信息
     */
    ProjectStatisticsVo getStatistics(Long projectId);

    /**
     * 更新项目信息
     *
     * @param dto 更新参数
     * @return 是否成功
     */
    Boolean updateProject(ProjectUpdateDto dto);
}
