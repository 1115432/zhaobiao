package com.matai.formula.service.form;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.ISheetRenderService;
import com.matai.formula.service.ITemplateRepository;
import org.springframework.stereotype.Component;

/**
 * 市场调研报告处理器
 */
@Component
public class MarketResearchFormProcessor extends AbstractSheetFormProcessor {

    public MarketResearchFormProcessor(ITemplateRepository templateRepository,
                                       ISheetRenderService sheetRenderService,
                                       IFormTplMetaService formTplMetaService,
                                       LegacyFormContentAdapterRegistry legacyFormContentAdapterRegistry,
                                       ObjectMapper objectMapper) {
        super(templateRepository, sheetRenderService, formTplMetaService, legacyFormContentAdapterRegistry, objectMapper);
    }

    @Override
    public String pageKey() {
        return "market_research_report";
    }

    @Override
    protected void applyCustomTransform(FormDocument document) {
        // 当前试点页可由通用逻辑直接覆盖
    }

    @Override
    protected void doValidate(FormDocument document) {
        // 当前试点页无需额外校验
    }
}
