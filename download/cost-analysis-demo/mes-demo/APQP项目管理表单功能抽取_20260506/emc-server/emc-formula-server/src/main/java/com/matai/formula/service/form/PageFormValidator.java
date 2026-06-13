package com.matai.formula.service.form;

import com.matai.formula.pojo.vo.sheet.FormDocument;

/**
 * 页面级表单校验器
 */
public interface PageFormValidator {

    boolean supports(String pageKey);

    String pageKey();

    void validate(FormDocument document);
}
