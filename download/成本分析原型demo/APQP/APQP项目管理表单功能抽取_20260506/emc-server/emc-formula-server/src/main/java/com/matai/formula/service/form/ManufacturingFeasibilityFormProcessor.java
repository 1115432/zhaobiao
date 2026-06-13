package com.matai.formula.service.form;

import cn.hutool.core.util.StrUtil;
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
 * 新产品制造可行性报告处理器
 */
@Component
public class ManufacturingFeasibilityFormProcessor extends AbstractSheetFormProcessor {

    public ManufacturingFeasibilityFormProcessor(ITemplateRepository templateRepository,
                                                 ISheetRenderService sheetRenderService,
                                                 IFormTplMetaService formTplMetaService,
                                                 LegacyFormContentAdapterRegistry legacyFormContentAdapterRegistry,
                                                 ObjectMapper objectMapper) {
        super(templateRepository, sheetRenderService, formTplMetaService, legacyFormContentAdapterRegistry, objectMapper);
    }

    @Override
    public String pageKey() {
        return "manufacturing_feasibility";
    }

    @Override
    protected void applyCustomTransform(FormDocument document) {
        document.getFields().put("_sheet_headerLine",
                "表格编号：" + document.getFooter().getFileCode() + "    版本：" + document.getFooter().getTplVersion());
        // 绑定字段为 productName（产品名称），跨表单引用规则常使用 /fields/projectName
        Object pn = document.getFields().get("projectName");
        Object productName = document.getFields().get("productName");
        if ((pn == null || StrUtil.isBlank(String.valueOf(pn)))
                && productName != null && !StrUtil.isBlank(String.valueOf(productName))) {
            document.getFields().put("projectName", productName);
        }
        document.getFields().put("customerName", fallback(document.getFields().get("customerName"), document.getFields().get("drafter")));
        document.getFields().put("_sheet_standardsBlock", asString(document.getFields().get("standardsContent")));
        document.getFields().put("_sheet_devExperienceSummary", buildDevExperienceSummary(document));
        document.getFields().put("_sheet_signoffSummary", buildSignoffSummary(document));
    }

    @Override
    protected void doValidate(FormDocument document) {
        // 试点页先使用通用校验
    }

    @SuppressWarnings("unchecked")
    private String buildDevExperienceSummary(FormDocument document) {
        List<String> lines = new ArrayList<>();
        boolean hasExistingTech = Boolean.TRUE.equals(document.getFields().get("devExperience_hasExistingTech"));
        boolean bottomCheck = Boolean.TRUE.equals(document.getFields().get("devExperience_bottomCheck"));
        lines.add("是否有现有技术 " + checkboxLine(hasExistingTech));
        lines.add("现有产品：" + asString(document.getFields().get("devExperience_product")));
        lines.add("现有技术：" + asString(document.getFields().get("devExperience_change")));
        Object rawItems = document.getFields().get("devExperience");
        if (rawItems instanceof List) {
            List<Map<String, Object>> items = (List<Map<String, Object>>) rawItems;
            for (Map<String, Object> item : items) {
                String label = asString(item.get("label"));
                boolean checked = Boolean.TRUE.equals(item.get("checked"));
                String description = asString(item.get("description"));
                lines.add(label + " " + (checked ? "√" : "□") + " " + description);
            }
        }
        lines.add("现有设备是否能满足现在生产要求 " + checkboxLine(bottomCheck));
        return joinLines(lines);
    }

    private String buildSignoffSummary(FormDocument document) {
        FormDocument.SignoffValue drafter = document.getSignoff().get("drafter");
        FormDocument.SignoffValue reviewer = document.getSignoff().get("reviewer");
        List<String> parts = new ArrayList<>();
        if (drafter != null) {
            parts.add("制定: " + drafter.getName() + " " + drafter.getDate());
        }
        if (reviewer != null) {
            parts.add("审核: " + reviewer.getName() + " " + reviewer.getDate());
        }
        return String.join("    ", parts);
    }

    private String checkboxLine(boolean checked) {
        return checked ? "√是  □否" : "□是  √否";
    }

    private Object fallback(Object preferred, Object fallback) {
        String preferredText = asString(preferred);
        return preferredText.isEmpty() ? fallback : preferred;
    }
}
