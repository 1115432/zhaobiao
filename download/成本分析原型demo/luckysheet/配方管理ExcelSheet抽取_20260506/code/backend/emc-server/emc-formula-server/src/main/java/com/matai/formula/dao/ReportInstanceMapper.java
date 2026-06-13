package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ReportInstance;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报告实例数据访问层
 *
 * @author Matai
 * @date 2026-03-05
 */
@Mapper
public interface ReportInstanceMapper extends BaseMapper<ReportInstance> {
}
