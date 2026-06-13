package com.matai.formula.service.form;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.matai.core.exception.MataiException;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 新产品开发立项申请报告校验器
 */
@Component
public class ProjectApplicationFormValidator implements PageFormValidator {

    @Override
    public boolean supports(String pageKey) {
        return pageKey().equals(pageKey);
    }

    @Override
    public String pageKey() {
        return "project_application";
    }

    @Override
    public void validate(FormDocument document) {
        if (StrUtil.isBlank((String) document.getFields().get("devRequirementContent"))) {
            throw new MataiException("开发要求不能为空");
        }
        Object devAnalysisTable = document.getFields().get("devAnalysisTable");
        if (!(devAnalysisTable instanceof List) || CollUtil.isEmpty((List<?>) devAnalysisTable)) {
            throw new MataiException("设计与开发可行性分析表不能为空");
        }
    }
}
