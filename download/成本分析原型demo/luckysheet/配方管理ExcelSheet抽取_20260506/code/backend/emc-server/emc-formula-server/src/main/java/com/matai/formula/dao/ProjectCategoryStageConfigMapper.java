package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ProjectCategoryStageConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目分类阶段配置数据访问接口
 *
 * @author AI
 * @date 2026-01-09
 */
@Mapper
public interface ProjectCategoryStageConfigMapper extends BaseMapper<ProjectCategoryStageConfig> {

    /**
     * 根据项目分类ID查询阶段配置列表
     *
     * @param projectCategoryId 项目分类ID
     * @return 阶段配置列表（按stageOrder排序）
     */
    List<ProjectCategoryStageConfig> selectByProjectCategoryId(@Param("projectCategoryId") Long projectCategoryId);

    /**
     * 根据阶段名称和项目分类ID查询阶段配置
     *
     * @param stageName         阶段名称
     * @param projectCategoryId 项目分类ID
     * @return 阶段配置实体
     */
    ProjectCategoryStageConfig selectByNameAndCategoryId(@Param("stageName") String stageName,
                                                          @Param("projectCategoryId") Long projectCategoryId);

    /**
     * 统计项目分类下的阶段数量
     *
     * @param projectCategoryId 项目分类ID
     * @return 阶段数量
     */
    Integer countByProjectCategoryId(@Param("projectCategoryId") Long projectCategoryId);

    /**
     * 查询项目分类下的最大排序值
     *
     * @param projectCategoryId 项目分类ID
     * @return 最大排序值
     */
    Integer selectMaxStageOrder(@Param("projectCategoryId") Long projectCategoryId);
}
