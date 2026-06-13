package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.DocNumberRuleMapper;
import com.matai.formula.pojo.bo.DocNumberRuleQuery;
import com.matai.formula.pojo.dto.DocNumberRuleSaveDto;
import com.matai.formula.pojo.entity.DocNumberRule;
import com.matai.formula.pojo.vo.DocNumberRuleListVo;
import com.matai.formula.service.IDocNumberRuleService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 受控编号规则服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocNumberRuleServiceImpl implements IDocNumberRuleService {

    private final DocNumberRuleMapper docNumberRuleMapper;

    @Override
    public List<DocNumberRuleListVo> list(DocNumberRuleQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<DocNumberRuleListVo> voList = docNumberRuleMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean save(DocNumberRuleSaveDto dto) {
        Long id = dto.getId();
        String ruleName = dto.getRuleName().trim();

        if (id == null) {
            // 新增：校验规则名称唯一
            Integer count = docNumberRuleMapper.countByName(ruleName);
            if (count != null && count > 0) {
                throw new MataiException("规则名称已存在");
            }

            DocNumberRule entity = new DocNumberRule();
            entity.setRuleName(ruleName);
            entity.setRuleExpr(dto.getRuleExpr());
            entity.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : 1);
            entity.setCreateBy(LoginUtil.getLoginUserId());
            entity.setUpdateBy(LoginUtil.getLoginUserId());
            docNumberRuleMapper.insert(entity);
        } else {
            // 编辑：校验数据存在
            DocNumberRule existing = docNumberRuleMapper.selectOne(new LambdaQueryWrapper<DocNumberRule>()
                    .eq(DocNumberRule::getId, id), false);
            if (existing == null) {
                throw new MataiException("数据不存在");
            }

            // 校验规则名称唯一（排除自身）
            Integer count = docNumberRuleMapper.countByNameExcludeId(ruleName, id);
            if (count != null && count > 0) {
                throw new MataiException("规则名称已存在");
            }

            docNumberRuleMapper.update(null, new LambdaUpdateWrapper<DocNumberRule>()
                    .set(DocNumberRule::getRuleName, ruleName)
                    .set(DocNumberRule::getRuleExpr, dto.getRuleExpr())
                    .set(DocNumberRule::getEnabled, dto.getEnabled())
                    .set(DocNumberRule::getUpdateBy, LoginUtil.getLoginUserId())
                    .eq(DocNumberRule::getId, id));
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String delete(Long id) {
        if (id == null) {
            return "not_found";
        }

        DocNumberRule existing = docNumberRuleMapper.selectOne(new LambdaQueryWrapper<DocNumberRule>()
                .eq(DocNumberRule::getId, id), false);
        if (existing == null) {
            return "not_found";
        }

        docNumberRuleMapper.deleteById(id);

        return "ok";
    }
}
