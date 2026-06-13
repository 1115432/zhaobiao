package com.matai.formula.service.form;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.TemplateDescriptor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 通用旧版表单适配器
 */
@Component
public class GenericLegacyFormContentAdapter implements LegacyFormContentAdapter {

    @Override
    public boolean supports(String pageKey) {
        return true;
    }

    @Override
    public String pageKey() {
        return "*";
    }

    @Override
    public FormDocument adapt(ProjectForm form,
                              Map<String, Object> raw,
                              FormMetaVO meta,
                              TemplateDescriptor descriptor) {
        FormDocument document = new FormDocument();
        document.setFormId(form.getId());
        document.setPageKey(form.getPageKey());
        document.setTemplateVersion(descriptor.getTplVersion());
        document.setFooter(new FormDocument.FooterValue());
        document.getFooter().setFileCode(descriptor.getFileCode());
        document.getFooter().setTplVersion(descriptor.getTplVersion());
        document.getFooter().setFileCodeVersion(descriptor.getFileCode() + "/" + descriptor.getTplVersion());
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
            // meta 往往只列部分字段；与 sheet 绑定的 techAnalysisContent 等若未出现在 sections，上面循环不会写入，保存会丢数据
            mergeExtraLegacyFields(document, safeRaw, collectSignoffFlatKeys(meta));
        } else {
            safeRaw.forEach((k, v) -> {
                if ("_sheetOverrides".equals(k) || "_footer_retentionYears".equals(k)) {
                    return;
                }
                document.getFields().put(k, v);
            });
        }

        if (safeRaw.containsKey("_footer_retentionYears")) {
            document.getFooter().setRetentionYears(asInteger(safeRaw.get("_footer_retentionYears")));
        }
        if (document.getFooter().getRetentionYears() == null && meta != null && meta.getFooter() != null) {
            document.getFooter().setRetentionYears(meta.getFooter().getRetentionYears());
        }
        if (document.getFooter().getRemark() == null && meta != null && meta.getFooter() != null) {
            document.getFooter().setRemark(meta.getFooter().getRemark());
        }

        Object rawOverrides = safeRaw.get("_sheetOverrides");
        if (rawOverrides instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> om = (Map<Object, Object>) rawOverrides;
            Map<String, String> so = new LinkedHashMap<>();
            om.forEach((k, v) -> so.put(String.valueOf(k), v == null ? "" : String.valueOf(v)));
            document.setSheetOverrides(so);
        }

        return document;
    }

    private Set<String> collectSignoffFlatKeys(FormMetaVO meta) {
        Set<String> keys = new LinkedHashSet<>();
        if (meta == null || meta.getSections() == null) {
            return keys;
        }
        for (FormMetaVO.FormSectionVO section : meta.getSections()) {
            if (section.getFields() == null) {
                continue;
            }
            for (FormMetaVO.FormFieldVO field : section.getFields()) {
                if ("signoff".equals(field.getType())) {
                    String key = field.getKey();
                    keys.add(key + "_name");
                    keys.add(key + "_date");
                }
            }
        }
        return keys;
    }

    /**
     * 合并前端提交的其余扁平字段（含 sheet 绑定字段、_sheet_* 派生占位等），避免仅出现在绑定 JSON、未写入 meta_json 的键丢失。
     */
    private void mergeExtraLegacyFields(FormDocument document,
                                        Map<String, Object> safeRaw,
                                        Set<String> signoffFlatKeys) {
        for (Map.Entry<String, Object> e : safeRaw.entrySet()) {
            String k = e.getKey();
            if (k == null) {
                continue;
            }
            if ("_sheetOverrides".equals(k) || "_footer_retentionYears".equals(k)) {
                continue;
            }
            if (k.startsWith("_table_")) {
                document.getFields().put(k.substring("_table_".length()), e.getValue());
                continue;
            }
            if (signoffFlatKeys.contains(k)) {
                continue;
            }
            document.getFields().put(k, e.getValue());
        }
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
