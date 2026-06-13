package com.matai.formula.service.form;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.ISheetRenderService;
import com.matai.formula.service.ITemplateRepository;
import org.springframework.stereotype.Component;

/**
 * 通用标准页处理器
 */
@Component
public class GenericSheetFormProcessor extends AbstractSheetFormProcessor {

    public GenericSheetFormProcessor(ITemplateRepository templateRepository,
                                     ISheetRenderService sheetRenderService,
                                     IFormTplMetaService formTplMetaService,
                                     LegacyFormContentAdapterRegistry legacyFormContentAdapterRegistry,
                                     ObjectMapper objectMapper) {
        super(templateRepository, sheetRenderService, formTplMetaService, legacyFormContentAdapterRegistry, objectMapper);
    }

    @Override
    public String pageKey() {
        return "*";
    }

    @Override
    protected void applyCustomTransform(FormDocument document) {
        // 通用处理器不做额外转换
    }

    @Override
    protected void doValidate(FormDocument document) {
        // 通用处理器不做额外校验
    }
}
