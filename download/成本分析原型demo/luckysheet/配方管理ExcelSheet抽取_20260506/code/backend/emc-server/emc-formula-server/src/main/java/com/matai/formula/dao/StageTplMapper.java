package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.StageTplQuery;
import com.matai.formula.pojo.entity.StageTpl;
import com.matai.formula.pojo.vo.StageTplListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 阶段主数据数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface StageTplMapper extends BaseMapper<StageTpl> {

    /**
     * 分页查询阶段主数据列表
     *
     * @param query 查询条件
     * @return 阶段主数据列表
     */
    List<StageTplListVo> listByQuery(@Param("query") StageTplQuery query);

    /**
     * 统计同名记录数量（用于唯一性校验）
     *
     * @param stageName 阶段名称
     * @return 同名记录数量
     */
    Integer countByName(@Param("stageName") String stageName);

    /**
     * 统计排除自身后的同名记录数量（用于编辑唯一性校验）
     *
     * @param stageName 阶段名称
     * @param excludeId 排除的ID
     * @return 同名记录数量
     */
    Integer countByNameExcludeId(@Param("stageName") String stageName, @Param("excludeId") Long excludeId);

    /**
     * 统计矩阵引用该阶段的数量
     *
     * @param stageTplId 阶段ID
     * @return 引用数量
     */
    Integer countMatrixRef(@Param("stageTplId") Long stageTplId);

    /**
     * 统计项目阶段实例引用该阶段的数量
     *
     * @param stageTplId 阶段ID
     * @return 引用数量
     */
    Integer countProjectStageRef(@Param("stageTplId") Long stageTplId);

    /**
     * 查询所有启用的阶段（用于项目生成）
     *
     * @return 启用的阶段列表
     */
    List<StageTpl> listEnabled();
}
