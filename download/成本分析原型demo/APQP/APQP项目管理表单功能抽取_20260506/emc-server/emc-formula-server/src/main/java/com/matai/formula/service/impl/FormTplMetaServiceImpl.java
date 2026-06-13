package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.dao.FormTplMapper;
import com.matai.formula.dao.FormTplMetaMapper;
import com.matai.formula.pojo.entity.FormTpl;
import com.matai.formula.pojo.entity.FormTplMeta;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.service.IFormTplMetaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 表单模板预览元数据服务实现
 *
 * @author AI
 * @date 2026-01-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FormTplMetaServiceImpl implements IFormTplMetaService {

    private final FormTplMetaMapper formTplMetaMapper;
    private final FormTplMapper formTplMapper;
    private final ObjectMapper objectMapper;

    @Override
    public FormMetaVO getPreviewMeta(Long formTplId) {
        if (formTplId == null) {
            return null;
        }

        // 查询元数据
        LambdaQueryWrapper<FormTplMeta> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormTplMeta::getFormTplId, formTplId);
        FormTplMeta meta = formTplMetaMapper.selectOne(wrapper);

        if (meta != null) {
            return convertToVO(meta);
        }

        // 如果没有预览定义，返回基础信息
        FormTpl formTpl = formTplMapper.selectById(formTplId);
        if (formTpl != null) {
            return buildBasicMeta(formTpl);
        }

        return null;
    }

    @Override
    public FormMetaVO getPreviewMetaByPageKey(String pageKey) {
        if (pageKey == null || pageKey.isEmpty()) {
            return null;
        }

        LambdaQueryWrapper<FormTplMeta> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormTplMeta::getPageKey, pageKey);
        FormTplMeta meta = formTplMetaMapper.selectOne(wrapper);

        if (meta != null) {
            return convertToVO(meta);
        }

        return null;
    }

    @Override
    public boolean hasPreviewMeta(Long formTplId) {
        if (formTplId == null) {
            return false;
        }

        LambdaQueryWrapper<FormTplMeta> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormTplMeta::getFormTplId, formTplId);
        return formTplMetaMapper.selectCount(wrapper) > 0;
    }

    /**
     * 将实体转换为VO
     */
    private FormMetaVO convertToVO(FormTplMeta meta) {
        FormMetaVO vo = new FormMetaVO();
        vo.setId(meta.getFormTplId());
        vo.setFormName(meta.getFormName());
        vo.setFileCode(meta.getFileCode());
        vo.setTplVersion(meta.getTplVersion());
        vo.setPageKey(meta.getPageKey());

        // 解析JSON
        if (meta.getMetaJson() != null && !meta.getMetaJson().isEmpty()) {
            try {
                Map<String, Object> jsonMap = objectMapper.readValue(meta.getMetaJson(),
                        new TypeReference<>() {
                        });
                
                // 解析sections
                if (jsonMap.containsKey("sections")) {
                    List<FormMetaVO.FormSectionVO> sections = objectMapper.convertValue(
                        jsonMap.get("sections"),
                            new TypeReference<>() {
                            });
                    vo.setSections(sections);
                }
                
                // 解析footer（从JSON中获取新字段）
                if (jsonMap.containsKey("footer")) {
                    FormMetaVO.FormFooterVO footer = objectMapper.convertValue(
                        jsonMap.get("footer"),
                            new TypeReference<>() {
                            });
                    // 合并数据库字段
                    if (meta.getRetentionYears() != null) {
                        footer.setRetentionYears(meta.getRetentionYears());
                    }
                    if (meta.getFooterRemark() != null && !meta.getFooterRemark().isEmpty()) {
                        footer.setRemark(meta.getFooterRemark());
                    }
                    vo.setFooter(footer);
                } else {
                    // 仅使用数据库字段
                    FormMetaVO.FormFooterVO footer = new FormMetaVO.FormFooterVO();
                    footer.setRetentionYears(meta.getRetentionYears());
                    footer.setRemark(meta.getFooterRemark());
                    vo.setFooter(footer);
                }
            } catch (JsonProcessingException e) {
                log.error("解析表单元数据JSON失败: formTplId={}", meta.getFormTplId(), e);
                // 解析失败时使用数据库字段
                FormMetaVO.FormFooterVO footer = new FormMetaVO.FormFooterVO();
                footer.setRetentionYears(meta.getRetentionYears());
                footer.setRemark(meta.getFooterRemark());
                vo.setFooter(footer);
            }
        } else {
            // 无JSON时使用数据库字段
            FormMetaVO.FormFooterVO footer = new FormMetaVO.FormFooterVO();
            footer.setRetentionYears(meta.getRetentionYears());
            footer.setRemark(meta.getFooterRemark());
            vo.setFooter(footer);
        }

        return vo;
    }

    /**
     * 构建基础元数据（无预览定义时）
     */
    private FormMetaVO buildBasicMeta(FormTpl formTpl) {
        FormMetaVO vo = new FormMetaVO();
        vo.setId(formTpl.getId());
        vo.setFormName(formTpl.getFormName());
        vo.setFileCode(formTpl.getFileCode());
        vo.setTplVersion(formTpl.getTplVersion());
        vo.setPageKey(formTpl.getPageKey());
        vo.setSections(null); // 无预览定义
        return vo;
    }
}
