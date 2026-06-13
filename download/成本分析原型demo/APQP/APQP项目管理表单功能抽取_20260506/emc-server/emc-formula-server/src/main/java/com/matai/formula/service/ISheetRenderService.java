package com.matai.formula.service;

import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetFormView;
import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.pojo.vo.sheet.TemplateSheet;

/**
 * 标准页渲染服务
 */
public interface ISheetRenderService {

    SheetFormView render(TemplateSheet template, TemplateBinding binding, FormDocument document);
}
