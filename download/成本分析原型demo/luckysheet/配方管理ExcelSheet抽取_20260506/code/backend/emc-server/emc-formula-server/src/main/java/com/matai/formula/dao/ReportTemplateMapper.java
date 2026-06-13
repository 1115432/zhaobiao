package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ReportTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报告模板数据访问层
 *
 * @author Matai
 * @date 2026-03-05
 */
@Mapper
public interface ReportTemplateMapper extends BaseMapper<ReportTemplate> {
}
