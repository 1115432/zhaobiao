package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ReportCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报告分类数据访问层
 *
 * @author Matai
 * @date 2026-03-05
 */
@Mapper
public interface ReportCategoryMapper extends BaseMapper<ReportCategory> {
}
