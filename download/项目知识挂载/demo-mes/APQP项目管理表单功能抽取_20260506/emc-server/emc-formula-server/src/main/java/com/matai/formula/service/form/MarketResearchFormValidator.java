package com.matai.formula.service.form;

import cn.hutool.core.util.StrUtil;
import com.matai.core.exception.MataiException;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import org.springframework.stereotype.Component;

/**
 * 市场调研报告校验器
 */
@Component
public class MarketResearchFormValidator implements PageFormValidator {

    @Override
    public boolean supports(String pageKey) {
        return pageKey().equals(pageKey);
    }

    @Override
    public String pageKey() {
        return "market_research_report";
    }

    @Override
    public void validate(FormDocument document) {
        if (StrUtil.isBlank((String) document.getFields().get("marketOverview"))) {
            throw new MataiException("市场整体情况概述不能为空");
        }
        if (StrUtil.isBlank((String) document.getFields().get("rdSuggestion"))) {
            throw new MataiException("新产品研发建议不能为空");
        }
    }
}
