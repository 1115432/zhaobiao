package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.matai.formula.dao.FormTplMapper;
import com.matai.formula.pojo.entity.FormTpl;
import com.matai.formula.pojo.vo.FormTemplateVO;
import com.matai.formula.service.IFormTemplatePoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 表单模板池服务实现类
 *
 * @author AI
 * @date 2026-01-09
 */
@Service
@RequiredArgsConstructor
public class FormTemplatePoolServiceImpl implements IFormTemplatePoolService {

    private final FormTplMapper formTplMapper;

    @Override
    public List<FormTemplateVO> getTemplatePool() {
        LambdaQueryWrapper<FormTpl> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormTpl::getEnabled, 1)
               .orderByAsc(FormTpl::getId);
        
        List<FormTpl> formTpls = formTplMapper.selectList(wrapper);
        return convertToVOList(formTpls);
    }

    @Override
    public List<FormTemplateVO> getTemplatesByGroup(String groupName) {
        LambdaQueryWrapper<FormTpl> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormTpl::getEnabled, 1)
               .eq(FormTpl::getStageGroup, groupName)
               .orderByAsc(FormTpl::getId);
        
        List<FormTpl> formTpls = formTplMapper.selectList(wrapper);
        return convertToVOList(formTpls);
    }

    @Override
    public List<FormTemplateVO> searchTemplates(String keyword) {
        LambdaQueryWrapper<FormTpl> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormTpl::getEnabled, 1);
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(FormTpl::getFormName, keyword);
        }
        
        wrapper.orderByAsc(FormTpl::getId);
        
        List<FormTpl> formTpls = formTplMapper.selectList(wrapper);
        return convertToVOList(formTpls);
    }

    /**
     * 转换为VO列表
     */
    private List<FormTemplateVO> convertToVOList(List<FormTpl> formTpls) {
        return formTpls.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private FormTemplateVO convertToVO(FormTpl formTpl) {
        FormTemplateVO vo = new FormTemplateVO();
        vo.setId(formTpl.getId());
        vo.setFormName(formTpl.getFormName());
        vo.setFileCode(formTpl.getFileCode());
        vo.setTplVersion(formTpl.getTplVersion());
        vo.setPageKey(formTpl.getPageKey());
        vo.setStageGroup(formTpl.getStageGroup());
        vo.setUpdateTime(formTpl.getUpdateTime());
        return vo;
    }
}
