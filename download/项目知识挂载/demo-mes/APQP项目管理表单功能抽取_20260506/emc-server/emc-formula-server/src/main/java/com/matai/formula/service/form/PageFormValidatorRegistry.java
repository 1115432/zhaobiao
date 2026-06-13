package com.matai.formula.service.form;

import com.matai.formula.pojo.vo.sheet.FormDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 页面级校验器注册表
 */
@Component
@RequiredArgsConstructor
public class PageFormValidatorRegistry {

    private final List<PageFormValidator> validators;

    public void validate(String pageKey, FormDocument document) {
        for (PageFormValidator validator : validators) {
            if (validator.supports(pageKey)) {
                validator.validate(document);
            }
        }
    }
}
