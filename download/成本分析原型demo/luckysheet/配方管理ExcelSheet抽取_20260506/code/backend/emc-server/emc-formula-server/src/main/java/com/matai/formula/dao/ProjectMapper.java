package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.ProjectQuery;
import com.matai.formula.pojo.entity.Project;
import com.matai.formula.pojo.vo.ProjectListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {

    /**
     * 分页查询项目列表
     *
     * @param query 查询条件
     * @return 项目列表
     */
    List<ProjectListVo> listByQuery(@Param("query") ProjectQuery query);

    /**
     * 查询指定前缀的最大编号序号（用于编号自动生成，带行锁防并发）
     *
     * @param prefix 编号前缀
     * @return 最大序号
     */
    Integer getMaxCodeSequenceByPrefix(@Param("prefix") String prefix);
}
