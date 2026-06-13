package com.matai.formula.service.reference;

import com.matai.core.exception.MataiException;
import com.matai.formula.pojo.dto.FormReferenceRulePersistDto;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DERIVED 规则在同模板内来源路径依赖环检测（与运行时拓扑排序一致）
 *
 * @author AI
 * @date 2026-04-01
 */
@Component
public class FormReferenceRuleGraphValidator {

    private static final String RULE_TYPE_DERIVED = "DERIVED";
    private static final String SOURCE_TYPE_FORM_FIELD = "FORM_FIELD";

    /**
     * @param ownerFormTplId 当前配置所属模板 ID（apqp_form_reference_rule.form_tpl_id）
     * @param rules          参与物化的全部规则（含将写入的新规则）
     */
    public void validateDerivedAcyclic(Long ownerFormTplId, List<FormReferenceRulePersistDto> rules) {
        if (ownerFormTplId == null || rules == null || rules.isEmpty()) {
            return;
        }
        List<FormReferenceRulePersistDto> derived = rules.stream()
                .filter(r -> RULE_TYPE_DERIVED.equalsIgnoreCase(nullToEmpty(r.getRuleType())))
                .filter(r -> r.getEnabled() == null || Boolean.TRUE.equals(r.getEnabled()))
                .collect(Collectors.toList());
        if (derived.isEmpty()) {
            return;
        }

        Map<String, Integer> targetPathToIndex = new LinkedHashMap<>();
        for (int i = 0; i < derived.size(); i++) {
            FormReferenceRulePersistDto.TargetDto t = derived.get(i).getTarget();
            if (t != null && t.getPath() != null && ownerFormTplId.equals(t.getFormTplId())) {
                targetPathToIndex.put(t.getPath(), i);
            }
        }

        List<Set<Integer>> outgoing = new ArrayList<>();
        List<Integer> indegree = new ArrayList<>();
        for (int i = 0; i < derived.size(); i++) {
            outgoing.add(new LinkedHashSet<>());
            indegree.add(0);
        }

        for (int i = 0; i < derived.size(); i++) {
            List<FormReferenceRulePersistDto.SourceDto> sources = derived.get(i).getSources();
            if (sources == null) {
                continue;
            }
            for (FormReferenceRulePersistDto.SourceDto source : sources) {
                if (!SOURCE_TYPE_FORM_FIELD.equalsIgnoreCase(normalizeType(source.getSourceType()))) {
                    continue;
                }
                if (source.getPath() == null || source.getFormTplId() == null
                        || !ownerFormTplId.equals(source.getFormTplId())) {
                    continue;
                }
                Integer dep = targetPathToIndex.get(source.getPath());
                if (dep == null || Objects.equals(dep, i)) {
                    continue;
                }
                if (outgoing.get(dep).add(i)) {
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
        List<Integer> ordered = new ArrayList<>();
        while (!queue.isEmpty()) {
            int idx = queue.removeFirst();
            ordered.add(idx);
            for (Integer next : outgoing.get(idx)) {
                indegree.set(next, indegree.get(next) - 1);
                if (indegree.get(next) == 0) {
                    queue.addLast(next);
                }
            }
        }
        if (ordered.size() == derived.size()) {
            return;
        }
        LinkedHashSet<String> involved = new LinkedHashSet<>();
        Set<Integer> seenIdx = new LinkedHashSet<>(ordered);
        for (int i = 0; i < derived.size(); i++) {
            if (!seenIdx.contains(i)) {
                involved.add(derived.get(i).getRuleId());
            }
        }
        throw new MataiException("引用规则存在循环依赖（DERIVED），涉及 ruleId: " + String.join(", ", involved));
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String normalizeType(String t) {
        if (t == null || t.isBlank()) {
            return SOURCE_TYPE_FORM_FIELD;
        }
        return t.toUpperCase(Locale.ROOT);
    }
}
