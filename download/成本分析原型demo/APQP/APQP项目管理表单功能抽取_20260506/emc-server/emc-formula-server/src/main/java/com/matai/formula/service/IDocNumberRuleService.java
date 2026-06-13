package com.matai.formula.service;

import com.matai.formula.pojo.bo.DocNumberRuleQuery;
import com.matai.formula.pojo.dto.DocNumberRuleSaveDto;
import com.matai.formula.pojo.vo.DocNumberRuleListVo;

import java.util.List;

/**
 * 受控编号规则服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IDocNumberRuleService {

    /**
     * 分页查询受控编号规则列表
     *
     * @param query 查询条件
     * @return 受控编号规则列表
     */
    List<DocNumberRuleListVo> list(DocNumberRuleQuery query);

    /**
     * 保存受控编号规则（新增或编辑）
     *
     * @param dto 保存参数
     * @return 是否成功
     */
    Boolean save(DocNumberRuleSaveDto dto);

    /**
     * 删除受控编号规则
     *
     * @param id 规则ID
     * @return 删除结果（ok/not_found）
     */
    String delete(Long id);
}
