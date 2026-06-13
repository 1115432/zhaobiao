package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.dao.CustomerMapper;
import com.matai.formula.dao.FormTplMetaMapper;
import com.matai.formula.dao.ProjectFormMapper;
import com.matai.formula.dao.ProjectMapper;
import com.matai.formula.pojo.entity.Customer;
import com.matai.formula.pojo.entity.FormTplMeta;
import com.matai.formula.pojo.entity.Project;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ProjectFormSnapshot;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.service.IFormReferenceResolveService;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.IProjectFormSnapshotService;
import com.matai.formula.service.ITemplateRepository;
import com.matai.formula.service.form.FormDocumentLegacyConverter;
import com.matai.formula.service.form.FormProcessor;
import com.matai.formula.service.form.FormProcessorRegistry;
import com.matai.formula.service.reference.FormReferenceResolveResult;
import com.matai.formula.service.reference.FormReferenceRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FormReferenceResolveServiceImpl implements IFormReferenceResolveService {

    private static final String RULE_TYPE_SHARED_SOURCE = "SHARED_SOURCE";
    private static final String RULE_TYPE_DERIVED = "DERIVED";
    private static final String SOURCE_TYPE_FORM_FIELD = "FORM_FIELD";
    private static final String SOURCE_TYPE_PRESET = "PRESET";
    private static final String SOURCE_TYPE_STATIC = "STATIC";
    private static final String FILL_MODE_ON_LOAD_EDITABLE = "ON_LOAD_EDITABLE";
    private static final String FILL_MODE_ON_LOAD_READONLY = "ON_LOAD_READONLY";
    private static final String SOURCE_REVISION_SAME_THEN_CURRENT = "SAME_REVISION_THEN_CURRENT";
    private static final String SOURCE_REVISION_CURRENT_ONLY = "CURRENT_ONLY";
    private static final String SOURCE_REVISION_LATEST_SNAPSHOT_OR_CURRENT = "LATEST_SNAPSHOT_OR_CURRENT";

    private final ProjectFormMapper projectFormMapper;
    private final ProjectMapper projectMapper;
    private final CustomerMapper customerMapper;
    private final FormTplMetaMapper formTplMetaMapper;
    private final IProjectFormSnapshotService projectFormSnapshotService;
    private final IFormTplMetaService formTplMetaService;
    private final ITemplateRepository templateRepository;
    private final FormProcessorRegistry formProcessorRegistry;
    private final FormDocumentLegacyConverter formDocumentLegacyConverter;
    private final ObjectMapper objectMapper;

    @Override
    public FormReferenceResolveResult resolve(ProjectForm currentForm,
                                              Integer revision,
                                              FormDocument currentDocument,
                                              FormMetaVO formMeta) {
        FormReferenceResolveResult result = new FormReferenceResolveResult();
        result.setDocument(currentDocument);
        result.setFormMeta(formMeta);
        if (currentForm == null || currentDocument == null || currentForm.getProjectId() == null) {
            return result;
        }

        LinkedHashSet<String> warnings = new LinkedHashSet<>();
        Map<Long, ProjectForm> projectForms = loadProjectForms(currentForm.getProjectId());
        if (projectForms.isEmpty()) {
            result.setReferenceWarnings(new ArrayList<>(warnings));
            return result;
        }

        List<RuleHolder> allRules = loadProjectRules(projectForms.keySet(), warnings);
        if (allRules.isEmpty()) {
            result.setReferenceWarnings(new ArrayList<>(warnings));
            return result;
        }

        ResolutionContext context = new ResolutionContext(currentForm, revision, currentDocument, projectForms, warnings);
        Set<String> readonlyFieldKeys = new LinkedHashSet<>();
        resolveRulesForForm(currentForm, currentDocument, allRules, context, readonlyFieldKeys);

        applyReadonlyMetadata(formMeta, readonlyFieldKeys);
        result.setReadonlySheetTargets(resolveReadonlySheetTargets(currentForm.getPageKey(), readonlyFieldKeys));
        result.setReferenceWarnings(new ArrayList<>(warnings));
        return result;
    }

    private void resolveRulesForForm(ProjectForm activeForm,
                                     FormDocument activeDocument,
                                     List<RuleHolder> allRules,
                                     ResolutionContext context,
                                     Set<String> readonlyFieldKeys) {
        List<RuleHolder> sharedRules = allRules.stream()
                .filter(holder -> isSharedRule(holder.rule()))
                .filter(holder -> ruleTargetsCurrentForm(holder.rule(), activeForm))
                .sorted(rulePriorityComparator())
                .toList();
        for (RuleHolder holder : sharedRules) {
            applySharedRule(holder.rule(), activeForm, activeDocument, allRules, context, readonlyFieldKeys);
        }

        List<RuleHolder> derivedRules = allRules.stream()
                .filter(holder -> isDerivedRule(holder.rule()))
                .filter(holder -> targetMatchesForm(holder.rule().getTarget(), activeForm))
                .sorted(rulePriorityComparator())
                .toList();
        for (RuleHolder holder : sortDerivedRules(derivedRules, activeForm, context.warnings())) {
            applyDerivedRule(holder.rule(), activeForm, activeDocument, allRules, context, readonlyFieldKeys);
        }
    }

    private Map<Long, ProjectForm> loadProjectForms(Long projectId) {
        List<ProjectForm> forms = projectFormMapper.selectList(new LambdaQueryWrapper<ProjectForm>()
                .eq(ProjectForm::getProjectId, projectId));
        Map<Long, ProjectForm> byTplId = new LinkedHashMap<>();
        for (ProjectForm form : forms) {
            if (form.getFormTplId() != null && !byTplId.containsKey(form.getFormTplId())) {
                byTplId.put(form.getFormTplId(), form);
            }
        }
        return byTplId;
    }

    private List<RuleHolder> loadProjectRules(Collection<Long> formTplIds, LinkedHashSet<String> warnings) {
        if (formTplIds == null || formTplIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<FormTplMeta> metas = formTplMetaMapper.selectList(new LambdaQueryWrapper<FormTplMeta>()
                .in(FormTplMeta::getFormTplId, formTplIds));
        List<RuleHolder> rules = new ArrayList<>();
        for (FormTplMeta meta : metas) {
            if (meta.getReferenceRulesJson() == null || meta.getReferenceRulesJson().isBlank()) {
                continue;
            }
            try {
                List<FormReferenceRule> parsed = objectMapper.readValue(
                        meta.getReferenceRulesJson(),
                        new TypeReference<List<FormReferenceRule>>() {}
                );
                if (parsed == null) {
                    continue;
                }
                for (FormReferenceRule rule : parsed) {
                    rules.add(new RuleHolder(meta.getFormTplId(), meta.getPageKey(), rule));
                }
            } catch (Exception ex) {
                warnings.add("模板 " + meta.getFormTplId() + " 的引用规则 JSON 解析失败");
            }
        }
        return rules;
    }

    private boolean isSharedRule(FormReferenceRule rule) {
        return rule != null && RULE_TYPE_SHARED_SOURCE.equalsIgnoreCase(nullToEmpty(rule.getRuleType()));
    }

    private boolean isDerivedRule(FormReferenceRule rule) {
        return rule != null && RULE_TYPE_DERIVED.equalsIgnoreCase(nullToEmpty(rule.getRuleType()));
    }

    private boolean ruleTargetsCurrentForm(FormReferenceRule rule, ProjectForm currentForm) {
        if (rule == null || currentForm == null) {
            return false;
        }
        if (isSharedRule(rule)) {
            return rule.getTargets() != null && rule.getTargets().stream().anyMatch(target -> targetMatchesForm(target, currentForm));
        }
        return targetMatchesForm(rule.getTarget(), currentForm);
    }

    private boolean targetMatchesForm(FormReferenceRule.TargetRef target, ProjectForm form) {
        if (target == null || form == null) {
            return false;
        }
        if (target.getFormTplId() != null && Objects.equals(target.getFormTplId(), form.getFormTplId())) {
            return true;
        }
        return target.getPageKey() != null && target.getPageKey().equals(form.getPageKey());
    }

    private void applySharedRule(FormReferenceRule rule,
                                 ProjectForm activeForm,
                                 FormDocument activeDocument,
                                 List<RuleHolder> allRules,
                                 ResolutionContext context,
                                 Set<String> readonlyFieldKeys) {
        SourceValue sourceValue = resolveSourceValue(rule, rule.getSource(), activeForm, activeDocument, allRules, context);
        if (!sourceValue.available() || rule.getTargets() == null) {
            return;
        }
        for (FormReferenceRule.TargetRef target : rule.getTargets()) {
            if (!targetMatchesForm(target, activeForm)) {
                continue;
            }
            applyResolvedValue(rule, target, sourceValue.value(), activeDocument, readonlyFieldKeys);
        }
    }

    private void applyDerivedRule(FormReferenceRule rule,
                                  ProjectForm activeForm,
                                  FormDocument activeDocument,
                                  List<RuleHolder> allRules,
                                  ResolutionContext context,
                                  Set<String> readonlyFieldKeys) {
        List<FormReferenceRule.SourceRef> sources = rule.getSources() == null ? Collections.emptyList() : rule.getSources();
        List<SourceValue> values = new ArrayList<>();
        for (FormReferenceRule.SourceRef source : sources) {
            SourceValue sourceValue = resolveSourceValue(rule, source, activeForm, activeDocument, allRules, context);
            if (sourceValue.available()) {
                values.add(sourceValue);
            }
        }
        if (values.isEmpty()) {
            return;
        }
        Object mergedValue = mergeValues(rule, values, context.warnings());
        if (mergedValue == MissingValue.INSTANCE) {
            return;
        }
        applyResolvedValue(rule, rule.getTarget(), mergedValue, activeDocument, readonlyFieldKeys);
    }

    private void applyResolvedValue(FormReferenceRule rule,
                                    FormReferenceRule.TargetRef target,
                                    Object value,
                                    FormDocument currentDocument,
                                    Set<String> readonlyFieldKeys) {
        if (target == null || target.getPath() == null || target.getPath().isBlank()) {
            return;
        }
        String fillMode = normalizeFillMode(rule.getFillMode());
        Object existing = readPointer(currentDocument, target.getPath());
        if (FILL_MODE_ON_LOAD_EDITABLE.equals(fillMode) && !isBlankValue(existing)) {
            return;
        }
        writePointer(currentDocument, target.getPath(), deepCopyValue(value));
        if (FILL_MODE_ON_LOAD_READONLY.equals(fillMode)) {
            String topLevelFieldKey = extractTopLevelFieldKey(target.getPath());
            if (topLevelFieldKey != null) {
                readonlyFieldKeys.add(topLevelFieldKey);
            }
        }
    }

    private List<RuleHolder> sortDerivedRules(List<RuleHolder> rules,
                                              ProjectForm currentForm,
                                              LinkedHashSet<String> warnings) {
        if (rules.isEmpty()) {
            return rules;
        }
        Map<String, Integer> targetPathIndex = new LinkedHashMap<>();
        for (int i = 0; i < rules.size(); i++) {
            FormReferenceRule.TargetRef target = rules.get(i).rule().getTarget();
            if (target != null && target.getPath() != null) {
                targetPathIndex.put(target.getPath(), i);
            }
        }

        List<Set<Integer>> outgoing = new ArrayList<>();
        List<Integer> indegree = new ArrayList<>();
        for (int i = 0; i < rules.size(); i++) {
            outgoing.add(new LinkedHashSet<>());
            indegree.add(0);
        }

        for (int i = 0; i < rules.size(); i++) {
            List<FormReferenceRule.SourceRef> sources = rules.get(i).rule().getSources();
            if (sources == null) {
                continue;
            }
            for (FormReferenceRule.SourceRef source : sources) {
                if (!SOURCE_TYPE_FORM_FIELD.equalsIgnoreCase(normalizeSourceType(source))
                        || source.getPath() == null
                        || !sourceMatchesForm(source, currentForm)) {
                    continue;
                }
                Integer dependency = targetPathIndex.get(source.getPath());
                if (dependency == null || dependency == i) {
                    continue;
                }
                if (outgoing.get(dependency).add(i)) {
                    indegree.set(i, indegree.get(i) + 1);
                }
            }
        }

        Deque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < indegree.size(); i++) {
            if (indegree.get(i) == 0) {
                queue.add(i);
            }
        }

        List<RuleHolder> ordered = new ArrayList<>();
        while (!queue.isEmpty()) {
            Integer index = queue.removeFirst();
            ordered.add(rules.get(index));
            for (Integer next : outgoing.get(index)) {
                indegree.set(next, indegree.get(next) - 1);
                if (indegree.get(next) == 0) {
                    queue.addLast(next);
                }
            }
        }

        if (ordered.size() != rules.size()) {
            warnings.add("引用规则存在环或无法拓扑排序，已按优先级继续处理当前页");
            LinkedHashSet<RuleHolder> seen = new LinkedHashSet<>(ordered);
            for (RuleHolder rule : rules) {
                if (!seen.contains(rule)) {
                    ordered.add(rule);
                }
            }
        }
        return ordered;
    }

    /*
    private SourceValue resolveSourceValue(FormReferenceRule rule,
                                           FormReferenceRule.SourceRef source,
                                           ProjectForm activeForm,
                                           FormDocument activeDocument,
                                           List<RuleHolder> allRules,
                                           ResolutionContext context) {
        if (source == null) {
            return SourceValue.unavailable();
        }
        String sourceType = normalizeSourceType(source);
        if (SOURCE_TYPE_PRESET.equals(sourceType)) {
            return SourceValue.available(resolvePresetValue(source.getPresetKey(), context.currentForm()));
        }
        if (SOURCE_TYPE_STATIC.equals(sourceType)) {
            Object staticValue = source.getStaticValue() != null ? source.getStaticValue() : source.getValue();
            return SourceValue.available(staticValue);
        }

        FormDocument sourceDocument = resolveSourceDocument(rule, source, activeForm, activeDocument, allRules, context);
        if (sourceDocument == null) {
            context.warnings().add(ruleLabel(rule) + " 缺少源表单");
            return SourceValue.unavailable();
        }
        String path = normalizeSourcePath(source);
        Object value = readPointer(sourceDocument, path);
        if (value == MissingValue.INSTANCE) {
            context.warnings().add(ruleLabel(rule) + " 源路径不存在: " + path);
            return SourceValue.unavailable();
        }
        return SourceValue.available(value);
    }

    private FormDocument resolveSourceDocument(FormReferenceRule rule,
                                               FormReferenceRule.SourceRef source,
                                               ProjectForm activeForm,
                                               FormDocument activeDocument,
                                               List<RuleHolder> allRules,
                                               ResolutionContext context) {
        if (sourceMatchesForm(source, activeForm)) {
            return activeDocument;
        }
        ProjectForm sourceForm = locateSourceForm(source, context.projectForms());
        if (sourceForm == null) {
            return null;
        }
        if (context.resolvingFormIds().contains(sourceForm.getId())) {
            context.warnings().add(ruleLabel(rule) + " 检测到跨表单循环引用");
            return null;
        }
        String policy = normalizeRevisionPolicy(rule, source);
        String cacheKey = sourceForm.getId() + "|" + policy + "|" + (context.revision() == null ? "" : context.revision());
        if (context.sourceCache().containsKey(cacheKey)) {
            return context.sourceCache().get(cacheKey);
        }
        context.resolvingFormIds().add(sourceForm.getId());
        try {
            ProjectForm contentCarrier = resolveSourceFormCarrier(sourceForm, context.revision(), policy);
            FormDocument document = loadDocument(contentCarrier);
            resolveRulesForForm(contentCarrier, document, allRules, context, new LinkedHashSet<>());
            context.sourceCache().put(cacheKey, document);
            return document;
        } finally {
            context.resolvingFormIds().remove(sourceForm.getId());
        }
    }

    }
    */

    private SourceValue resolveSourceValue(FormReferenceRule rule,
                                           FormReferenceRule.SourceRef source,
                                           ProjectForm activeForm,
                                           FormDocument activeDocument,
                                           List<RuleHolder> allRules,
                                           ResolutionContext context) {
        if (source == null) {
            return SourceValue.unavailable();
        }
        String sourceType = normalizeSourceType(source);
        if (SOURCE_TYPE_PRESET.equals(sourceType)) {
            return SourceValue.available(resolvePresetValue(source.getPresetKey(), context.currentForm()));
        }
        if (SOURCE_TYPE_STATIC.equals(sourceType)) {
            Object staticValue = source.getStaticValue() != null ? source.getStaticValue() : source.getValue();
            return SourceValue.available(staticValue);
        }

        FormDocument sourceDocument = resolveSourceDocument(rule, source, activeForm, activeDocument, allRules, context);
        if (sourceDocument == null) {
            context.warnings().add(ruleLabel(rule) + " \u7f3a\u5c11\u6e90\u8868\u5355");
            return SourceValue.unavailable();
        }
        String path = normalizeSourcePath(source);
        Object value = readPointer(sourceDocument, path);
        if (value == MissingValue.INSTANCE) {
            context.warnings().add(ruleLabel(rule) + " \u6e90\u8def\u5f84\u4e0d\u5b58\u5728: " + path);
            return SourceValue.unavailable();
        }
        return SourceValue.available(value);
    }

    private FormDocument resolveSourceDocument(FormReferenceRule rule,
                                               FormReferenceRule.SourceRef source,
                                               ProjectForm activeForm,
                                               FormDocument activeDocument,
                                               List<RuleHolder> allRules,
                                               ResolutionContext context) {
        if (sourceMatchesForm(source, activeForm)) {
            return activeDocument;
        }
        ProjectForm sourceForm = locateSourceForm(source, context.projectForms());
        if (sourceForm == null) {
            return null;
        }
        if (context.resolvingFormIds().contains(sourceForm.getId())) {
            context.warnings().add(ruleLabel(rule) + " \u68c0\u6d4b\u5230\u8de8\u8868\u5355\u5faa\u73af\u5f15\u7528");
            return null;
        }
        String policy = normalizeRevisionPolicy(rule, source);
        String cacheKey = sourceForm.getId() + "|" + policy + "|" + (context.revision() == null ? "" : context.revision());
        if (context.sourceCache().containsKey(cacheKey)) {
            return context.sourceCache().get(cacheKey);
        }
        context.resolvingFormIds().add(sourceForm.getId());
        try {
            ProjectForm contentCarrier = resolveSourceFormCarrier(sourceForm, context.revision(), policy);
            FormDocument document = loadDocument(contentCarrier);
            resolveRulesForForm(contentCarrier, document, allRules, context, new LinkedHashSet<>());
            context.sourceCache().put(cacheKey, document);
            return document;
        } finally {
            context.resolvingFormIds().remove(sourceForm.getId());
        }
    }

    private ProjectForm locateSourceForm(FormReferenceRule.SourceRef source, Map<Long, ProjectForm> projectForms) {
        if (source.getFormTplId() != null && projectForms.containsKey(source.getFormTplId())) {
            return projectForms.get(source.getFormTplId());
        }
        if (source.getPageKey() == null || source.getPageKey().isBlank()) {
            return null;
        }
        return projectForms.values().stream()
                .filter(form -> source.getPageKey().equals(form.getPageKey()))
                .findFirst()
                .orElse(null);
    }

    private ProjectForm resolveSourceFormCarrier(ProjectForm sourceForm, Integer revision, String revisionPolicy) {
        if (SOURCE_REVISION_LATEST_SNAPSHOT_OR_CURRENT.equals(revisionPolicy)) {
            ProjectFormSnapshot latestSnapshot = projectFormSnapshotService.getLatest(sourceForm.getId());
            if (latestSnapshot == null) {
                return sourceForm;
            }
            return buildSnapshotCarrier(sourceForm, latestSnapshot);
        }
        if (revision == null || SOURCE_REVISION_CURRENT_ONLY.equals(revisionPolicy)) {
            return sourceForm;
        }
        ProjectFormSnapshot snapshot = projectFormSnapshotService.getLatestByRevision(sourceForm.getId(), revision);
        if (snapshot == null && SOURCE_REVISION_SAME_THEN_CURRENT.equals(revisionPolicy)) {
            return sourceForm;
        }
        if (snapshot == null) {
            return sourceForm;
        }
        return buildSnapshotCarrier(sourceForm, snapshot);
    }

    private ProjectForm buildSnapshotCarrier(ProjectForm sourceForm, ProjectFormSnapshot snapshot) {
        ProjectForm carrier = new ProjectForm();
        carrier.setId(sourceForm.getId());
        carrier.setProjectId(sourceForm.getProjectId());
        carrier.setProjectStageId(sourceForm.getProjectStageId());
        carrier.setFormTplId(sourceForm.getFormTplId());
        carrier.setFormName(sourceForm.getFormName());
        carrier.setFileCode(sourceForm.getFileCode());
        carrier.setPageKey(sourceForm.getPageKey());
        carrier.setStatus(sourceForm.getStatus());
        carrier.setRevision(snapshot.getRevision());
        carrier.setOwnerId(sourceForm.getOwnerId());
        carrier.setOwnerName(sourceForm.getOwnerName());
        carrier.setReviewerId(sourceForm.getReviewerId());
        carrier.setReviewerName(sourceForm.getReviewerName());
        carrier.setDepartmentId(sourceForm.getDepartmentId());
        carrier.setDepartmentName(sourceForm.getDepartmentName());
        carrier.setPlanCompleteDate(sourceForm.getPlanCompleteDate());
        carrier.setFormContent(snapshot.getFormContent());
        return carrier;
    }

    private FormDocument loadDocument(ProjectForm sourceForm) {
        boolean supported = templateRepository.supports(sourceForm.getPageKey()) && formProcessorRegistry.get(sourceForm.getPageKey()) != null;
        if (supported) {
            FormProcessor processor = formProcessorRegistry.get(sourceForm.getPageKey());
            return processor.loadDocument(sourceForm, null);
        }
        FormMetaVO meta = formTplMetaService.getPreviewMeta(sourceForm.getFormTplId());
        Map<String, Object> raw = parseLegacyContent(sourceForm.getFormContent());
        return formDocumentLegacyConverter.fromLegacy(sourceForm, raw, meta);
    }

    private Map<String, Object> parseLegacyContent(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(rawJson, new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (Exception ex) {
            return Collections.emptyMap();
        }
    }

    private Object resolvePresetValue(String presetKey, ProjectForm currentForm) {
        if (presetKey == null || presetKey.isBlank() || currentForm.getProjectId() == null) {
            return null;
        }
        Project project = projectMapper.selectById(currentForm.getProjectId());
        if (project == null) {
            return null;
        }
        return switch (presetKey) {
            case "project.projectName" -> project.getProjectName();
            case "project.projectCode" -> project.getProjectCode();
            case "project.productModel" -> project.getProductModel();
            case "project.productGroup" -> project.getProductGroup();
            case "project.projectType" -> project.getProjectType();
            case "project.ownerName" -> project.getOwnerName();
            case "project.customerId" -> project.getCustomerId();
            case "project.customerName" -> resolveCustomerName(project.getCustomerId());
            default -> null;
        };
    }

    private String resolveCustomerName(Long customerId) {
        if (customerId == null) {
            return null;
        }
        Customer customer = customerMapper.selectById(customerId);
        return customer == null ? null : customer.getName();
    }

    private Object mergeValues(FormReferenceRule rule,
                               List<SourceValue> values,
                               LinkedHashSet<String> warnings) {
        String mergePolicy = nullToEmpty(rule.getMergePolicy()).toUpperCase(Locale.ROOT);
        return switch (mergePolicy) {
            case "CONCAT_TEXT" -> mergeConcat(rule, values);
            case "OVERWRITE_BY_ORDER" -> mergeOverwrite(values);
            case "JSON_DEEP_MERGE" -> mergeJson(rule, values, warnings);
            case "REPLACE_ARRAY" -> mergeReplaceArray(rule, values, warnings);
            case "FIRST_NON_BLANK" -> mergeFirstNonBlank(values);
            default -> mergeFirstNonBlank(values);
        };
    }

    private Object mergeFirstNonBlank(List<SourceValue> values) {
        for (SourceValue value : values) {
            if (!isBlankValue(value.value())) {
                return value.value();
            }
        }
        return MissingValue.INSTANCE;
    }

    private Object mergeOverwrite(List<SourceValue> values) {
        if (values.isEmpty()) {
            return MissingValue.INSTANCE;
        }
        return values.get(values.size() - 1).value();
    }

    private Object mergeConcat(FormReferenceRule rule, List<SourceValue> values) {
        String separator = rule.getMergeOptions() != null && rule.getMergeOptions().getSeparator() != null
                ? rule.getMergeOptions().getSeparator()
                : "\n";
        List<String> labels = rule.getMergeOptions() == null ? Collections.emptyList() : rule.getMergeOptions().getPrefixLabels();
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            Object raw = values.get(i).value();
            if (isBlankValue(raw)) {
                continue;
            }
            String text = String.valueOf(raw);
            if (labels != null && i < labels.size() && labels.get(i) != null && !labels.get(i).isBlank()) {
                text = labels.get(i) + "：" + text;
            }
            parts.add(text);
        }
        if (parts.isEmpty()) {
            return MissingValue.INSTANCE;
        }
        return String.join(separator, parts);
    }

    private Object mergeJson(FormReferenceRule rule, List<SourceValue> values, LinkedHashSet<String> warnings) {
        Map<String, Object> merged = new LinkedHashMap<>();
        boolean hasMap = false;
        for (SourceValue value : values) {
            if (value.value() instanceof Map<?, ?> mapValue) {
                deepMergeInto(merged, mapValue);
                hasMap = true;
            } else if (value.value() instanceof List<?>) {
                return deepCopyValue(value.value());
            } else if (value.value() != null) {
                warnings.add(ruleLabel(rule) + " 的 JSON_DEEP_MERGE 仅支持对象/数组源");
            }
        }
        return hasMap ? merged : MissingValue.INSTANCE;
    }

    private Object mergeReplaceArray(FormReferenceRule rule, List<SourceValue> values, LinkedHashSet<String> warnings) {
        Object last = mergeOverwrite(values);
        if (last == MissingValue.INSTANCE) {
            return last;
        }
        if (last instanceof List<?>) {
            return deepCopyValue(last);
        }
        warnings.add(ruleLabel(rule) + " 的 REPLACE_ARRAY 仅支持数组源");
        return MissingValue.INSTANCE;
    }

    private void deepMergeInto(Map<String, Object> target, Map<?, ?> source) {
        for (Map.Entry<?, ?> entry : source.entrySet()) {
            String key = String.valueOf(entry.getKey());
            Object sourceValue = entry.getValue();
            Object existingValue = target.get(key);
            if (existingValue instanceof Map<?, ?> existingMap && sourceValue instanceof Map<?, ?> sourceMap) {
                Map<String, Object> nested = new LinkedHashMap<>();
                deepMergeInto(nested, existingMap);
                deepMergeInto(nested, sourceMap);
                target.put(key, nested);
            } else {
                target.put(key, deepCopyValue(sourceValue));
            }
        }
    }

    private void applyReadonlyMetadata(FormMetaVO formMeta, Set<String> readonlyFieldKeys) {
        if (formMeta == null || formMeta.getSections() == null || readonlyFieldKeys.isEmpty()) {
            return;
        }
        formMeta.getSections().forEach(section -> {
            if (section.getFields() == null) {
                return;
            }
            section.getFields().forEach(field -> {
                if (readonlyFieldKeys.contains(field.getKey())) {
                    field.setReadonly(true);
                }
            });
        });
    }

    private List<String> resolveReadonlySheetTargets(String pageKey, Set<String> readonlyFieldKeys) {
        if (pageKey == null
                || pageKey.isBlank()
                || readonlyFieldKeys.isEmpty()
                || !templateRepository.supports(pageKey)) {
            return Collections.emptyList();
        }
        TemplateBinding binding = templateRepository.loadBinding(pageKey);
        if (binding == null || binding.getBindings() == null) {
            return Collections.emptyList();
        }
        LinkedHashSet<String> targets = new LinkedHashSet<>();
        for (TemplateBinding.BindingRule rule : binding.getBindings()) {
            if (rule.getField() != null && readonlyFieldKeys.contains(rule.getField()) && rule.getTarget() != null) {
                targets.add(rule.getTarget());
            }
        }
        return new ArrayList<>(targets);
    }

    private boolean sourceMatchesForm(FormReferenceRule.SourceRef source, ProjectForm currentForm) {
        if (source == null || currentForm == null) {
            return false;
        }
        if (source.getFormTplId() != null && Objects.equals(source.getFormTplId(), currentForm.getFormTplId())) {
            return true;
        }
        return source.getPageKey() != null && source.getPageKey().equals(currentForm.getPageKey());
    }

    private String normalizeSourceType(FormReferenceRule.SourceRef source) {
        if (source == null || source.getSourceType() == null || source.getSourceType().isBlank()) {
            return SOURCE_TYPE_FORM_FIELD;
        }
        return source.getSourceType().toUpperCase(Locale.ROOT);
    }

    private String normalizeFillMode(String fillMode) {
        if (fillMode == null || fillMode.isBlank()) {
            return FILL_MODE_ON_LOAD_READONLY;
        }
        return fillMode.toUpperCase(Locale.ROOT);
    }

    private String normalizeRevisionPolicy(FormReferenceRule rule, FormReferenceRule.SourceRef source) {
        if (source != null && source.getSourceRevisionPolicy() != null && !source.getSourceRevisionPolicy().isBlank()) {
            return source.getSourceRevisionPolicy().toUpperCase(Locale.ROOT);
        }
        if (rule != null && rule.getSourceRevisionPolicy() != null && !rule.getSourceRevisionPolicy().isBlank()) {
            return rule.getSourceRevisionPolicy().toUpperCase(Locale.ROOT);
        }
        return SOURCE_REVISION_CURRENT_ONLY;
    }

    private String normalizeSourcePath(FormReferenceRule.SourceRef source) {
        if (source == null) {
            return "/fields";
        }
        if (source.getPath() != null && !source.getPath().isBlank()) {
            return source.getPath();
        }
        if ("FORM_FIELDS".equalsIgnoreCase(nullToEmpty(source.getScope()))) {
            return "/fields";
        }
        return "/fields";
    }

    private Object readPointer(FormDocument document, String pointer) {
        if (pointer == null || pointer.isBlank() || "/".equals(pointer)) {
            return document;
        }
        List<String> tokens = parsePointer(pointer);
        if (tokens.isEmpty()) {
            return document;
        }
        Object current = switch (tokens.get(0)) {
            case "fields" -> document.getFields();
            case "signoff" -> document.getSignoff();
            case "footer" -> document.getFooter();
            default -> MissingValue.INSTANCE;
        };
        for (int i = 1; i < tokens.size(); i++) {
            if (current == MissingValue.INSTANCE || current == null) {
                return MissingValue.INSTANCE;
            }
            current = readChild(current, tokens.get(i));
        }
        return current == null ? "" : current;
    }

    private Object readChild(Object current, String token) {
        if (current instanceof Map<?, ?> map) {
            return map.containsKey(token) ? map.get(token) : MissingValue.INSTANCE;
        }
        if (current instanceof List<?> list) {
            if (!isInteger(token)) {
                return MissingValue.INSTANCE;
            }
            int index = Integer.parseInt(token);
            return index >= 0 && index < list.size() ? list.get(index) : MissingValue.INSTANCE;
        }
        if (current instanceof FormDocument.FooterValue footer) {
            return switch (token) {
                case "fileCode" -> footer.getFileCode();
                case "tplVersion" -> footer.getTplVersion();
                case "fileCodeVersion" -> footer.getFileCodeVersion();
                case "retentionYears" -> footer.getRetentionYears();
                case "remark" -> footer.getRemark();
                default -> MissingValue.INSTANCE;
            };
        }
        if (current instanceof FormDocument.SignoffValue signoff) {
            return switch (token) {
                case "name" -> signoff.getName();
                case "date" -> signoff.getDate();
                default -> MissingValue.INSTANCE;
            };
        }
        return MissingValue.INSTANCE;
    }

    private void writePointer(FormDocument document, String pointer, Object value) {
        List<String> tokens = parsePointer(pointer);
        if (tokens.isEmpty()) {
            return;
        }
        String root = tokens.get(0);
        if ("fields".equals(root)) {
            writeFieldsPath(document.getFields(), tokens.subList(1, tokens.size()), value);
            return;
        }
        if ("signoff".equals(root) && tokens.size() >= 3) {
            FormDocument.SignoffValue signoff = document.getSignoff()
                    .computeIfAbsent(tokens.get(1), ignored -> new FormDocument.SignoffValue());
            if ("name".equals(tokens.get(2))) {
                signoff.setName(value == null ? "" : String.valueOf(value));
            } else if ("date".equals(tokens.get(2))) {
                signoff.setDate(value == null ? "" : String.valueOf(value));
            }
            return;
        }
        if ("footer".equals(root) && tokens.size() >= 2) {
            if (document.getFooter() == null) {
                document.setFooter(new FormDocument.FooterValue());
            }
            switch (tokens.get(1)) {
                case "fileCode" -> document.getFooter().setFileCode(value == null ? "" : String.valueOf(value));
                case "tplVersion" -> document.getFooter().setTplVersion(value == null ? "" : String.valueOf(value));
                case "fileCodeVersion" -> document.getFooter().setFileCodeVersion(value == null ? "" : String.valueOf(value));
                case "remark" -> document.getFooter().setRemark(value == null ? "" : String.valueOf(value));
                case "retentionYears" -> document.getFooter().setRetentionYears(asInteger(value));
                default -> {
                }
            }
        }
    }

    private void writeFieldsPath(Map<String, Object> fields, List<String> tokens, Object value) {
        if (tokens.isEmpty()) {
            return;
        }
        Object current = fields;
        for (int i = 0; i < tokens.size() - 1; i++) {
            String token = tokens.get(i);
            String nextToken = tokens.get(i + 1);
            if (current instanceof Map<?, ?> currentMap) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) currentMap;
                Object next = map.get(token);
                if (next == null) {
                    next = isInteger(nextToken) ? new ArrayList<>() : new LinkedHashMap<String, Object>();
                    map.put(token, next);
                }
                current = next;
                continue;
            }
            if (current instanceof List<?> currentList && isInteger(token)) {
                @SuppressWarnings("unchecked")
                List<Object> list = (List<Object>) currentList;
                int index = Integer.parseInt(token);
                ensureListSize(list, index + 1);
                Object next = list.get(index);
                if (next == null) {
                    next = isInteger(nextToken) ? new ArrayList<>() : new LinkedHashMap<String, Object>();
                    list.set(index, next);
                }
                current = next;
            }
        }
        String finalToken = tokens.get(tokens.size() - 1);
        if (current instanceof Map<?, ?> currentMap) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) currentMap;
            map.put(finalToken, value);
            return;
        }
        if (current instanceof List<?> currentList && isInteger(finalToken)) {
            @SuppressWarnings("unchecked")
            List<Object> list = (List<Object>) currentList;
            int index = Integer.parseInt(finalToken);
            ensureListSize(list, index + 1);
            list.set(index, value);
        }
    }

    private void ensureListSize(List<Object> list, int size) {
        while (list.size() < size) {
            list.add(null);
        }
    }

    private List<String> parsePointer(String pointer) {
        if (pointer == null || pointer.isBlank() || "/".equals(pointer)) {
            return Collections.emptyList();
        }
        return List.of(pointer.substring(1).split("/")).stream()
                .map(this::decodePointerToken)
                .collect(Collectors.toList());
    }

    private String decodePointerToken(String token) {
        return token.replace("~1", "/").replace("~0", "~");
    }

    private String extractTopLevelFieldKey(String pointer) {
        List<String> tokens = parsePointer(pointer);
        if (tokens.size() < 2 || !"fields".equals(tokens.get(0))) {
            return null;
        }
        return tokens.get(1);
    }

    private Object deepCopyValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> copy = new LinkedHashMap<>();
            map.forEach((key, nestedValue) -> copy.put(String.valueOf(key), deepCopyValue(nestedValue)));
            return copy;
        }
        if (value instanceof List<?> list) {
            List<Object> copy = new ArrayList<>(list.size());
            list.forEach(item -> copy.add(deepCopyValue(item)));
            return copy;
        }
        return value;
    }

    private boolean isBlankValue(Object value) {
        if (value == null || value == MissingValue.INSTANCE) {
            return true;
        }
        if (value instanceof String str) {
            return str.isBlank();
        }
        if (value instanceof Collection<?> collection) {
            return collection.isEmpty();
        }
        if (value instanceof Map<?, ?> map) {
            return map.isEmpty();
        }
        return false;
    }

    private boolean isInteger(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        for (int i = 0; i < token.length(); i++) {
            if (!Character.isDigit(token.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private Integer asInteger(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Comparator<RuleHolder> rulePriorityComparator() {
        return Comparator.comparingInt(holder -> holder.rule().getPriority() == null ? 0 : holder.rule().getPriority());
    }

    private String ruleLabel(FormReferenceRule rule) {
        return "规则 " + (rule.getRuleId() == null || rule.getRuleId().isBlank() ? "[未命名]" : rule.getRuleId());
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private record RuleHolder(Long ownerFormTplId, String ownerPageKey, FormReferenceRule rule) {
    }

    private record SourceValue(boolean available, Object value) {
        private static SourceValue available(Object value) {
            return new SourceValue(true, value);
        }

        private static SourceValue unavailable() {
            return new SourceValue(false, null);
        }
    }

    private record ResolutionContext(ProjectForm currentForm,
                                     Integer revision,
                                     FormDocument currentDocument,
                                     Map<Long, ProjectForm> projectForms,
                                     LinkedHashSet<String> warnings,
                                     Map<String, FormDocument> sourceCache,
                                     Set<Long> resolvingFormIds) {
        private ResolutionContext(ProjectForm currentForm,
                                  Integer revision,
                                  FormDocument currentDocument,
                                  Map<Long, ProjectForm> projectForms,
                                  LinkedHashSet<String> warnings) {
            this(currentForm,
                    revision,
                    currentDocument,
                    projectForms,
                    warnings,
                    new LinkedHashMap<>(),
                    new LinkedHashSet<>(currentForm != null && currentForm.getId() != null
                            ? List.of(currentForm.getId())
                            : Collections.emptyList()));
        }
    }

    private enum MissingValue {
        INSTANCE
    }
}
