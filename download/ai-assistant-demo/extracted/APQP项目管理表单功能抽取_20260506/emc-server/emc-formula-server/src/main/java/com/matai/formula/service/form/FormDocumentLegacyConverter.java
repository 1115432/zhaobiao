package com.matai.formula.service.form;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class FormDocumentLegacyConverter {

    public FormDocument fromLegacy(ProjectForm form, Map<String, Object> raw, FormMetaVO meta) {
        FormDocument document = new FormDocument();
        document.setFormId(form.getId());
        document.setPageKey(form.getPageKey());
        document.setTemplateVersion(meta == null ? null : meta.getTplVersion());
        document.setFooter(new FormDocument.FooterValue());
        document.getFooter().setFileCode(meta != null && meta.getFileCode() != null ? meta.getFileCode() : form.getFileCode());
        document.getFooter().setTplVersion(meta == null ? null : meta.getTplVersion());
        if (document.getFooter().getFileCode() != null && document.getFooter().getTplVersion() != null) {
            document.getFooter().setFileCodeVersion(document.getFooter().getFileCode() + "/" + document.getFooter().getTplVersion());
        }
        if (meta != null && meta.getFooter() != null) {
            document.getFooter().setRetentionYears(meta.getFooter().getRetentionYears());
            document.getFooter().setRemark(meta.getFooter().getRemark());
        }

        Map<String, Object> safeRaw = raw == null ? Collections.emptyMap() : raw;
        if (meta != null && meta.getSections() != null) {
            meta.getSections().forEach(section -> {
                if (section.getFields() == null) {
                    return;
                }
                section.getFields().forEach(field -> {
                    String key = field.getKey();
                    if ("signoff".equals(field.getType())) {
                        FormDocument.SignoffValue signoffValue = document.getSignoff()
                                .computeIfAbsent(key, ignored -> new FormDocument.SignoffValue());
                        signoffValue.setName(asString(safeRaw.get(key + "_name")));
                        signoffValue.setDate(asString(safeRaw.get(key + "_date")));
                    } else if ("table".equals(field.getType())) {
                        document.getFields().put(key, safeRaw.get("_table_" + key));
                    } else {
                        document.getFields().put(key, safeRaw.get(key));
                    }
                });
            });
        } else {
            safeRaw.forEach((key, value) -> {
                if (!"_footer_retentionYears".equals(key) && !"_sheetOverrides".equals(key)) {
                    document.getFields().put(key, value);
                }
            });
        }

        if (safeRaw.containsKey("_footer_retentionYears")) {
            document.getFooter().setRetentionYears(asInteger(safeRaw.get("_footer_retentionYears")));
        }
        Object rawOverrides = safeRaw.get("_sheetOverrides");
        if (rawOverrides instanceof Map<?, ?>) {
            Map<String, String> overrides = new LinkedHashMap<>();
            ((Map<?, ?>) rawOverrides).forEach((key, value) -> overrides.put(
                    String.valueOf(key),
                    value == null ? "" : String.valueOf(value)
            ));
            document.setSheetOverrides(overrides);
        }
        return document;
    }

    public Map<String, Object> toLegacy(FormDocument document) {
        Map<String, Object> legacy = new LinkedHashMap<>();
        document.getFields().forEach((key, value) -> {
            if (!key.startsWith("_sheet_")) {
                legacy.put(key, value);
            }
        });
        if (document.getSheetOverrides() != null && !document.getSheetOverrides().isEmpty()) {
            legacy.put("_sheetOverrides", new LinkedHashMap<>(document.getSheetOverrides()));
        }
        document.getSignoff().forEach((key, value) -> {
            legacy.put(key + "_name", value.getName());
            legacy.put(key + "_date", value.getDate());
        });
        if (document.getFooter() != null && document.getFooter().getRetentionYears() != null) {
            legacy.put("_footer_retentionYears", document.getFooter().getRetentionYears());
        }
        return legacy;
    }

    private String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private Integer asInteger(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
