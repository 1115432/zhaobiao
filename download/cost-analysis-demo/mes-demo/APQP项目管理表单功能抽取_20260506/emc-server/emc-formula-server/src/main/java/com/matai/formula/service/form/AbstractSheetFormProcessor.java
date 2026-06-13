package com.matai.formula.service.form;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.core.exception.MataiException;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetFormView;
import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.pojo.vo.sheet.TemplateDescriptor;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.ISheetRenderService;
import com.matai.formula.service.ITemplateRepository;
import lombok.RequiredArgsConstructor;

import java.util.*;

/**
 * 标准页处理器基类
 */
@RequiredArgsConstructor
public abstract class AbstractSheetFormProcessor implements FormProcessor {

    protected final ITemplateRepository templateRepository;
    protected final ISheetRenderService sheetRenderService;
    protected final IFormTplMetaService formTplMetaService;
    protected final LegacyFormContentAdapterRegistry legacyFormContentAdapterRegistry;
    protected final ObjectMapper objectMapper;

    @Override
    public boolean supports(String pageKey) {
        return pageKey().equals(pageKey) || "*".equals(pageKey());
    }

    @Override
    public FormDocument loadDocument(ProjectForm form, Integer revision) {
        FormMetaVO meta = loadMeta(form);
        TemplateDescriptor descriptor = templateRepository.loadDescriptor(form.getPageKey());
        TemplateBinding binding = templateRepository.loadBinding(form.getPageKey());
        FormDocument document = parseStoredContent(form, meta, descriptor);
        syncDocumentFromSheetOverrides(document, binding);
        applyCustomTransform(document);
        return document;
    }

    @Override
    public FormDocument normalizeForSave(ProjectForm form, Map<String, Object> requestData) {
        FormMetaVO meta = loadMeta(form);
        TemplateDescriptor descriptor = templateRepository.loadDescriptor(form.getPageKey());
        TemplateBinding binding = templateRepository.loadBinding(form.getPageKey());
        FormDocument document = buildDocumentFromLegacyMap(form, requestData, meta, descriptor);
        syncDocumentFromSheetOverrides(document, binding);
        applyCustomTransform(document);
        return document;
    }

    @Override
    public FormDocument afterReferenceResolved(ProjectForm form, FormDocument document) {
        if (document == null) {
            return null;
        }
        applyCustomTransform(document);
        return document;
    }

    @Override
    public void validate(ProjectForm form, FormDocument document) {
        FormMetaVO meta = loadMeta(form);
        if (meta != null && meta.getSections() != null) {
            for (FormMetaVO.FormSectionVO section : meta.getSections()) {
                if (section.getFields() == null) {
                    continue;
                }
                for (FormMetaVO.FormFieldVO field : section.getFields()) {
                    if (Boolean.TRUE.equals(field.getRequired())) {
                        Object value = document.getFields().get(field.getKey());
                        if ((value == null || StrUtil.isBlank(String.valueOf(value))) && !"signoff".equals(field.getType())) {
                            throw new MataiException(field.getLabel() + "不能为空");
                        }
                    }
                    if (field.getMaxLength() != null) {
                        Object value = document.getFields().get(field.getKey());
                        if (value != null && String.valueOf(value).length() > field.getMaxLength()) {
                            throw new MataiException(field.getLabel() + "长度不能超过" + field.getMaxLength());
                        }
                    }
                }
            }
        }
        doValidate(document);
    }

    @Override
    public SheetFormView render(ProjectForm form, FormDocument document) {
        // 引用解析可能在 load/normalize 之后改写 fields（如 standardsContent），
        // 必须在渲染前刷新 _sheet_* 等派生占位字段，否则绑定区仍显示旧值。
        applyCustomTransform(document);
        return sheetRenderService.render(
                templateRepository.loadTemplate(form.getPageKey()),
                templateRepository.loadBinding(form.getPageKey()),
                document
        );
    }

    @Override
    public Map<String, Object> toLegacyFormContent(FormDocument document) {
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

    protected abstract void applyCustomTransform(FormDocument document);

    protected abstract void doValidate(FormDocument document);

    protected FormMetaVO loadMeta(ProjectForm form) {
        FormMetaVO meta = formTplMetaService.getPreviewMeta(form.getFormTplId());
        if (meta == null) {
            meta = formTplMetaService.getPreviewMetaByPageKey(form.getPageKey());
        }
        return meta;
    }

    protected FormDocument parseStoredContent(ProjectForm form, FormMetaVO meta, TemplateDescriptor descriptor) {
        if (StrUtil.isBlank(form.getFormContent())) {
            return buildDefaultDocument(form, meta, descriptor);
        }
        try {
            Map<String, Object> raw = objectMapper.readValue(form.getFormContent(), new TypeReference<Map<String, Object>>() {});
            if (raw.containsKey("fields") || raw.containsKey("signoff") || raw.containsKey("footer")) {
                FormDocument document = objectMapper.convertValue(raw, FormDocument.class);
                patchSystemFields(document, form, meta, descriptor);
                return document;
            }
            return adaptLegacyContent(form, raw, meta, descriptor);
        } catch (Exception e) {
            return buildDefaultDocument(form, meta, descriptor);
        }
    }

    protected FormDocument buildDocumentFromLegacyMap(ProjectForm form,
                                                      Map<String, Object> raw,
                                                      FormMetaVO meta,
                                                      TemplateDescriptor descriptor) {
        FormDocument document = adaptLegacyContent(form, raw, meta, descriptor);
        patchSystemFields(document, form, meta, descriptor);
        return document;
    }

    protected FormDocument adaptLegacyContent(ProjectForm form,
                                              Map<String, Object> raw,
                                              FormMetaVO meta,
                                              TemplateDescriptor descriptor) {
        LegacyFormContentAdapter adapter = legacyFormContentAdapterRegistry.get(form.getPageKey());
        if (adapter == null) {
            return buildDefaultDocument(form, meta, descriptor);
        }
        return adapter.adapt(form, raw, meta, descriptor);
    }

    protected FormDocument buildDefaultDocument(ProjectForm form, FormMetaVO meta, TemplateDescriptor descriptor) {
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
        return document;
    }

    protected void patchSystemFields(FormDocument document, ProjectForm form, FormMetaVO meta, TemplateDescriptor descriptor) {
        document.setFormId(form.getId());
        document.setPageKey(form.getPageKey());
        document.setTemplateVersion(descriptor.getTplVersion());
        if (document.getFooter() == null) {
            document.setFooter(new FormDocument.FooterValue());
        }
        if (StrUtil.isBlank(document.getFooter().getFileCode())) {
            document.getFooter().setFileCode(descriptor.getFileCode());
        }
        if (StrUtil.isBlank(document.getFooter().getTplVersion())) {
            document.getFooter().setTplVersion(descriptor.getTplVersion());
        }
        document.getFooter().setFileCodeVersion(document.getFooter().getFileCode() + "/" + document.getFooter().getTplVersion());
        if (meta != null && meta.getFooter() != null) {
            if (document.getFooter().getRetentionYears() == null) {
                document.getFooter().setRetentionYears(meta.getFooter().getRetentionYears());
            }
            if (StrUtil.isBlank(document.getFooter().getRemark())) {
                document.getFooter().setRemark(meta.getFooter().getRemark());
            }
        }
    }

    protected String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    protected Integer asInteger(Object value) {
        if (value == null || StrUtil.isBlank(String.valueOf(value))) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected String joinLines(List<String> lines) {
        return lines.stream()
                .filter(StrUtil::isNotBlank)
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");
    }

    private void syncDocumentFromSheetOverrides(FormDocument document, TemplateBinding binding) {
        if (document == null
                || binding == null
                || binding.getBindings() == null
                || binding.getBindings().isEmpty()
                || document.getSheetOverrides() == null
                || document.getSheetOverrides().isEmpty()) {
            return;
        }
        for (TemplateBinding.BindingRule rule : binding.getBindings()) {
            if (rule == null || StrUtil.isBlank(rule.getField()) || StrUtil.isBlank(rule.getTarget())) {
                continue;
            }
            if ("table".equals(rule.getType())) {
                syncTableRuleFromOverrides(document, rule);
                continue;
            }
            CellRange range = CellRange.parse(rule.getTarget());
            String key = range.startRow + "_" + range.startCol;
            if (!document.getSheetOverrides().containsKey(key)) {
                continue;
            }
            writeBoundValue(document, rule.getField(), document.getSheetOverrides().get(key));
        }
    }

    private void syncTableRuleFromOverrides(FormDocument document, TemplateBinding.BindingRule rule) {
        CellRange range = CellRange.parse(rule.getTarget());
        if (rule.getColumns() == null || rule.getColumns().isEmpty()) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> existingRows = document.getFields().get(rule.getField()) instanceof List
                ? (List<Map<String, Object>>) document.getFields().get(rule.getField())
                : Collections.emptyList();
        int availableRows = range.endRow - range.startRow + 1;
        int maxRows = rule.getMaxRows() == null ? availableRows : Math.min(rule.getMaxRows(), availableRows);
        List<Map<String, Object>> mergedRows = new ArrayList<>();
        boolean touched = false;
        for (int rowOffset = 0; rowOffset < maxRows; rowOffset++) {
            Map<String, Object> mergedRow = rowOffset < existingRows.size()
                    ? new LinkedHashMap<>(existingRows.get(rowOffset))
                    : new LinkedHashMap<>();
            boolean rowHasValue = false;
            boolean rowTouched = false;
            for (int colOffset = 0; colOffset < rule.getColumns().size(); colOffset++) {
                int targetCol = range.startCol + colOffset;
                if (targetCol > range.endCol) {
                    break;
                }
                String columnKey = rule.getColumns().get(colOffset);
                String overrideKey = (range.startRow + rowOffset) + "_" + targetCol;
                if (document.getSheetOverrides().containsKey(overrideKey)) {
                    mergedRow.put(columnKey, document.getSheetOverrides().get(overrideKey));
                    rowTouched = true;
                    touched = true;
                }
                Object mergedValue = mergedRow.get(columnKey);
                if (mergedValue != null && !StrUtil.isBlank(String.valueOf(mergedValue))) {
                    rowHasValue = true;
                }
            }
            if (rowTouched || rowHasValue) {
                mergedRows.add(mergedRow);
            }
        }
        if (touched) {
            document.getFields().put(rule.getField(), mergedRows);
        }
    }

    private void writeBoundValue(FormDocument document, String fieldPath, Object value) {
        if (fieldPath.startsWith("footer.")) {
            if (document.getFooter() == null) {
                document.setFooter(new FormDocument.FooterValue());
            }
            switch (fieldPath.substring("footer.".length())) {
                case "fileCode":
                    document.getFooter().setFileCode(asString(value));
                    return;
                case "tplVersion":
                    document.getFooter().setTplVersion(asString(value));
                    return;
                case "fileCodeVersion":
                    document.getFooter().setFileCodeVersion(asString(value));
                    return;
                case "remark":
                    document.getFooter().setRemark(asString(value));
                    return;
                case "retentionYears":
                    document.getFooter().setRetentionYears(asInteger(value));
                    return;
                default:
                    return;
            }
        }
        if (fieldPath.contains(".")) {
            String[] parts = fieldPath.split("\\.");
            if (parts.length == 2) {
                FormDocument.SignoffValue signoffValue = document.getSignoff()
                        .computeIfAbsent(parts[0], ignored -> new FormDocument.SignoffValue());
                if ("name".equals(parts[1])) {
                    signoffValue.setName(asString(value));
                    return;
                }
                if ("date".equals(parts[1])) {
                    signoffValue.setDate(asString(value));
                    return;
                }
            }
        }
        document.getFields().put(fieldPath, value);
    }

    private static class CellRange {
        private final int startRow;
        private final int startCol;
        private final int endRow;
        private final int endCol;

        private CellRange(int startRow, int startCol, int endRow, int endCol) {
            this.startRow = startRow;
            this.startCol = startCol;
            this.endRow = endRow;
            this.endCol = endCol;
        }

        private static CellRange parse(String target) {
            String[] parts = target.split(":");
            int[] start = parseCell(parts[0]);
            int[] end = parts.length > 1 ? parseCell(parts[1]) : start;
            return new CellRange(start[0], start[1], end[0], end[1]);
        }

        private static int[] parseCell(String coordinate) {
            String upper = coordinate.toUpperCase(Locale.ROOT);
            int splitIndex = 0;
            while (splitIndex < upper.length() && Character.isLetter(upper.charAt(splitIndex))) {
                splitIndex++;
            }
            String colPart = upper.substring(0, splitIndex);
            String rowPart = upper.substring(splitIndex);
            int col = 0;
            for (int i = 0; i < colPart.length(); i++) {
                col = col * 26 + (colPart.charAt(i) - 'A' + 1);
            }
            return new int[]{Integer.parseInt(rowPart), col};
        }
    }
}
