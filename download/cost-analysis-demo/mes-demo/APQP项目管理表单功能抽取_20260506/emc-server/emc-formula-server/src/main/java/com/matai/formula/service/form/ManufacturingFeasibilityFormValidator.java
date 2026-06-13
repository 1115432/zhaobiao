package com.matai.formula.service.form;

import com.matai.formula.pojo.vo.sheet.FormDocument;
import org.springframework.stereotype.Component;

/**
 * 新产品制造可行性报告页面级校验。
 * <p>
 * 草稿保存应允许分步填写；「技术可行性分析」「结论」等完整性不宜在此处强制，
 * 否则用户未填完即无法保存。必填项由 apqp_form_tpl_meta 中字段 {@code required} 与
 * {@link AbstractSheetFormProcessor#validate} 统一处理。
 */
@Component
public class ManufacturingFeasibilityFormValidator implements PageFormValidator {

    @Override
    public boolean supports(String pageKey) {
        return pageKey().equals(pageKey);
    }

    @Override
    public String pageKey() {
        return "manufacturing_feasibility";
    }

    @Override
    public void validate(FormDocument document) {
        //  intentionally empty — see class Javadoc
    }
}
