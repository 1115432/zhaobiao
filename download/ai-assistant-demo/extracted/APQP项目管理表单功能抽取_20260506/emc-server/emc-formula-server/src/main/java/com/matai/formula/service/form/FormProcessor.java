package com.matai.formula.service.form;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetFormView;

import java.util.Map;

/**
 * 标准页处理器
 */
public interface FormProcessor {

    boolean supports(String pageKey);

    String pageKey();

    FormDocument loadDocument(ProjectForm form, Integer revision);

    FormDocument normalizeForSave(ProjectForm form, Map<String, Object> requestData);

    default FormDocument afterReferenceResolved(ProjectForm form, FormDocument document) {
        return document;
    }

    void validate(ProjectForm form, FormDocument document);

    SheetFormView render(ProjectForm form, FormDocument document);

    Map<String, Object> toLegacyFormContent(FormDocument document);
}
