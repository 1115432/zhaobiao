package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ReportAudit;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报告审核记录数据访问层
 *
 * @author Matai
 * @date 2026-03-05
 */
@Mapper
public interface ReportAuditMapper extends BaseMapper<ReportAudit> {
}
