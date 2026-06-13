package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.FailureAnalysisBo;
import com.matai.formula.pojo.bo.FailureAnalysisQueryDto;
import com.matai.formula.pojo.entity.FailureAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 失效分析Mapper
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Mapper
public interface FailureAnalysisMapper extends BaseMapper<FailureAnalysis> {

    /**
     * 分页查询失效分析案例列表（关联配方名称）
     */
    List<FailureAnalysisBo> selectCasePage(@Param("query") FailureAnalysisQueryDto query, @Param("offset") int offset);

    /**
     * 查询失效分析案例总数
     */
    Long selectCaseCount(@Param("query") FailureAnalysisQueryDto query);

    /**
     * 获取当年最大案例序号
     */
    Integer selectMaxCaseSeq(@Param("yearPrefix") String yearPrefix);
}
