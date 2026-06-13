package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.DocNumberRuleQuery;
import com.matai.formula.pojo.entity.DocNumberRule;
import com.matai.formula.pojo.vo.DocNumberRuleListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 受控编号规则数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface DocNumberRuleMapper extends BaseMapper<DocNumberRule> {

    /**
     * 分页查询受控编号规则列表
     *
     * @param query 查询条件
     * @return 受控编号规则列表
     */
    List<DocNumberRuleListVo> listByQuery(@Param("query") DocNumberRuleQuery query);

    /**
     * 统计同名记录数量
     *
     * @param ruleName 规则名称
     * @return 同名记录数量
     */
    Integer countByName(@Param("ruleName") String ruleName);

    /**
     * 统计排除自身后的同名记录数量
     *
     * @param ruleName  规则名称
     * @param excludeId 排除的ID
     * @return 同名记录数量
     */
    Integer countByNameExcludeId(@Param("ruleName") String ruleName, @Param("excludeId") Long excludeId);
}
