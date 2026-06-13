package com.matai.formula.service.form;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.TemplateDescriptor;

import java.util.Map;

/**
 * 旧版表单内容适配器
 */
public interface LegacyFormContentAdapter {

    boolean supports(String pageKey);

    String pageKey();

    FormDocument adapt(ProjectForm form,
                       Map<String, Object> raw,
                       FormMetaVO meta,
                       TemplateDescriptor descriptor);
}
