package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ProjectCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 项目分类数据访问层（固定可选项主数据）
 *
 * @author Matai
 * @date 2025-12-30
 */
@Mapper
public interface ProjectCategoryMapper extends BaseMapper<ProjectCategory> {

    /**
     * 统计ID集合中存在且未删除的记录数（用于ID有效性校验）
     *
     * @param ids ID集合
     * @return 有效记录数
     */
    Integer countByIds(@Param("ids") List<Long> ids);

    /**
     * 查询未删除的项目分类列表（用于固定可选项下拉）
     *
     * @return 项目分类列表
     */
    @Select("SELECT * FROM apqp_project_category WHERE deleted = 0 ORDER BY id DESC")
    List<ProjectCategory> listEnabled();
}
