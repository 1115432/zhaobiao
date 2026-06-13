package com.matai.formula.service;

import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.pojo.vo.sheet.TemplateDescriptor;
import com.matai.formula.pojo.vo.sheet.TemplateSheet;

import java.util.List;

/**
 * APQP 标准页模板仓储
 */
public interface ITemplateRepository {

    boolean supports(String pageKey);

    TemplateDescriptor loadDescriptor(String pageKey);

    TemplateSheet loadTemplate(String pageKey);

    TemplateBinding loadBinding(String pageKey);

    List<TemplateDescriptor> listDescriptors();
}
