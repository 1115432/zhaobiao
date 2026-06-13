package com.matai.formula.service.form;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.ISheetRenderService;
import com.matai.formula.service.ITemplateRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 新产品开发立项申请报告处理器
 */
@Component
public class ProjectApplicationFormProcessor extends AbstractSheetFormProcessor {

    public ProjectApplicationFormProcessor(ITemplateRepository templateRepository,
                                           ISheetRenderService sheetRenderService,
                                           IFormTplMetaService formTplMetaService,
                                           LegacyFormContentAdapterRegistry legacyFormContentAdapterRegistry,
                                           ObjectMapper objectMapper) {
        super(templateRepository, sheetRenderService, formTplMetaService, legacyFormContentAdapterRegistry, objectMapper);
    }

    @Override
    public String pageKey() {
        return "project_application";
    }

    @Override
    protected void applyCustomTransform(FormDocument document) {
        document.getFields().put("_sheet_docNumber", document.getFooter().getFileCode());
        document.getFields().put("_sheet_tplVersion", document.getFooter().getTplVersion());
        document.getFields().put("_sheet_devAnalysisSummary", buildTableSummary(document.getFields().get("devAnalysisTable")));
        document.getFields().put("_sheet_profitSummary", buildTableSummary(document.getFields().get("profitTable")));
        document.getFields().put("_sheet_reviewSummary", joinLines(List.of(
                asString(document.getFields().get("reviewSummary")),
                asString(document.getFields().get("reviewContent"))
        )));
        document.getFields().put("_sheet_signoffSummary", buildSignoffSummary(document));
    }

    @Override
    protected void doValidate(FormDocument document) {
        // 试点页先使用通用校验
    }

    @SuppressWarnings("unchecked")
    private String buildTableSummary(Object rawTable) {
        if (!(rawTable instanceof List)) {
            return "";
        }
        List<Map<String, Object>> rows = (List<Map<String, Object>>) rawTable;
        List<String> lines = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            List<String> cells = new ArrayList<>();
            row.values().forEach(value -> {
                String text = asString(value);
                if (!text.isEmpty()) {
                    cells.add(text);
                }
            });
            if (!cells.isEmpty()) {
                lines.add(String.join(" | ", cells));
            }
        }
        return joinLines(lines);
    }

    private String buildSignoffSummary(FormDocument document) {
        List<String> parts = new ArrayList<>();
        document.getSignoff().forEach((key, value) -> {
            if (value != null && (!asString(value.getName()).isEmpty() || !asString(value.getDate()).isEmpty())) {
                parts.add(key + ": " + asString(value.getName()) + " " + asString(value.getDate()));
            }
        });
        return String.join("    ", parts);
    }
}
