package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ProjectStage;
import com.matai.formula.pojo.vo.ProjectStageVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目阶段实例数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface ProjectStageMapper extends BaseMapper<ProjectStage> {

    /**
     * 根据项目ID查询阶段实例列表
     *
     * @param projectId 项目ID
     * @return 阶段实例列表
     */
    List<ProjectStageVo> listByProjectId(@Param("projectId") Long projectId);

    /**
     * 批量插入项目阶段实例
     *
     * @param stages 阶段实例列表
     * @return 插入数量
     */
    int batchInsert(@Param("list") List<ProjectStage> stages);
}
