package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.ApqpFormReferenceRuleAuditMapper;
import com.matai.formula.dao.ApqpFormReferenceRuleMapper;
import com.matai.formula.dao.ApqpFormReferenceRuleSourceMapper;
import com.matai.formula.dao.ApqpFormReferenceRuleTargetMapper;
import com.matai.formula.dao.FormTplMapper;
import com.matai.formula.dao.FormTplMetaMapper;
import com.matai.formula.pojo.dto.FormReferenceRulePersistDto;
import com.matai.formula.pojo.entity.ApqpFormReferenceRule;
import com.matai.formula.pojo.entity.ApqpFormReferenceRuleAudit;
import com.matai.formula.pojo.entity.ApqpFormReferenceRuleSource;
import com.matai.formula.pojo.entity.ApqpFormReferenceRuleTarget;
import com.matai.formula.pojo.entity.FormTpl;
import com.matai.formula.pojo.entity.FormTplMeta;
import com.matai.formula.pojo.vo.FormReferenceRuleVo;
import com.matai.formula.service.IReferenceRuleAdminService;
import com.matai.formula.service.reference.FormReferenceRule;
import com.matai.formula.service.reference.FormReferenceRuleGraphValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 引用规则管理：校验、持久化、物化 reference_rules_json
 *
 * @author AI
 * @date 2026-04-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReferenceRuleAdminServiceImpl implements IReferenceRuleAdminService {

    private static final int MAX_ENABLED_RULES = 100;
    private static final String TYPE_DERIVED = "DERIVED";
    private static final String TYPE_SHARED = "SHARED_SOURCE";
    private static final String ST_FORM_FIELD = "FORM_FIELD";
    private static final Pattern RULE_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");

    private final ApqpFormReferenceRuleMapper ruleMapper;
    private final ApqpFormReferenceRuleSourceMapper sourceMapper;
    private final ApqpFormReferenceRuleTargetMapper targetMapper;
    private final ApqpFormReferenceRuleAuditMapper auditMapper;
    private final FormTplMapper formTplMapper;
    private final FormTplMetaMapper formTplMetaMapper;
    private final FormReferenceRuleGraphValidator graphValidator;
    private final ObjectMapper objectMapper;

    @Override
    public List<FormReferenceRuleVo> listByFormTplId(Long formTplId) {
        assertFormTplExists(formTplId);
        List<ApqpFormReferenceRule> rows = ruleMapper.selectList(new LambdaQueryWrapper<ApqpFormReferenceRule>()
                .eq(ApqpFormReferenceRule::getFormTplId, formTplId)
                .eq(ApqpFormReferenceRule::getDeleted, 0)
                .orderByAsc(ApqpFormReferenceRule::getPriority)
                .orderByAsc(ApqpFormReferenceRule::getRuleId));
        List<FormReferenceRuleVo> out = new ArrayList<>();
        for (ApqpFormReferenceRule row : rows) {
            out.add(toVo(row));
        }
        return out;
    }

    @Override
    public FormReferenceRuleVo getByRuleId(Long formTplId, String ruleId) {
        assertFormTplExists(formTplId);
        ApqpFormReferenceRule row = findActiveRule(formTplId, ruleId);
        if (row == null) {
            throw new MataiException("规则不存在");
        }
        return toVo(row);
    }

    @Override
    public void validate(Long formTplId, FormReferenceRulePersistDto dto, boolean forUpdate) {
        assertFormTplExists(formTplId);
        normalizeOrdinals(dto);
        validateRuleId(dto.getRuleId());
        validateStructure(formTplId, dto);
        List<FormReferenceRulePersistDto> merged = buildMergedForValidate(formTplId, dto, forUpdate);
        assertEnabledCount(merged);
        graphValidator.validateDerivedAcyclic(formTplId, merged);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long formTplId, FormReferenceRulePersistDto dto) {
        validate(formTplId, dto, false);
        if (findActiveRule(formTplId, dto.getRuleId()) != null) {
            throw new MataiException("ruleId 已存在");
        }

        ApqpFormReferenceRule entity = new ApqpFormReferenceRule();
        fillEntityFromDto(entity, dto, formTplId);
        entity.setRevision(0);
        entity.setDeleted(0);
        entity.setCreateBy(LoginUtil.getLoginUserId());
        entity.setUpdateBy(LoginUtil.getLoginUserId());
        ruleMapper.insert(entity);

        persistChildren(entity.getId(), dto);
        flushMaterialization(formTplId);
        writeAudit(formTplId, dto.getRuleId(), "CREATE", null, snapshotRuleJson(entity.getId()), LoginUtil.getLoginUserId());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long formTplId, String ruleId, FormReferenceRulePersistDto dto) {
        if (!ruleId.equals(dto.getRuleId())) {
            throw new MataiException("路径 ruleId 与 body.ruleId 不一致");
        }
        ApqpFormReferenceRule existing = findActiveRule(formTplId, ruleId);
        if (existing == null) {
            throw new MataiException("规则不存在");
        }
        if (dto.getRevision() == null || !dto.getRevision().equals(existing.getRevision())) {
            throw new MataiException("乐观锁 revision 不匹配，请刷新后重试");
        }
        validate(formTplId, dto, true);

        String before = snapshotRuleJson(existing.getId());
        fillEntityFromDto(existing, dto, formTplId);
        existing.setRevision(existing.getRevision() + 1);
        existing.setUpdateBy(LoginUtil.getLoginUserId());
        ruleMapper.update(null, new LambdaUpdateWrapper<ApqpFormReferenceRule>()
                .eq(ApqpFormReferenceRule::getId, existing.getId())
                .eq(ApqpFormReferenceRule::getDeleted, 0)
                .set(ApqpFormReferenceRule::getFormTplId, existing.getFormTplId())
                .set(ApqpFormReferenceRule::getRuleId, existing.getRuleId())
                .set(ApqpFormReferenceRule::getRuleType, existing.getRuleType())
                .set(ApqpFormReferenceRule::getEnabled, existing.getEnabled())
                .set(ApqpFormReferenceRule::getPriority, existing.getPriority())
                .set(ApqpFormReferenceRule::getFillMode, existing.getFillMode())
                .set(ApqpFormReferenceRule::getMergePolicy, existing.getMergePolicy())
                .set(ApqpFormReferenceRule::getMergeOptionsJson, existing.getMergeOptionsJson())
                .set(ApqpFormReferenceRule::getSharedValueKey, existing.getSharedValueKey())
                .set(ApqpFormReferenceRule::getSourceRevisionPolicy, existing.getSourceRevisionPolicy())
                .set(ApqpFormReferenceRule::getCardinality, existing.getCardinality())
                .set(ApqpFormReferenceRule::getSyncMode, existing.getSyncMode())
                .set(ApqpFormReferenceRule::getDescription, existing.getDescription())
                .set(ApqpFormReferenceRule::getTargetFormTplId, existing.getTargetFormTplId())
                .set(ApqpFormReferenceRule::getTargetPageKey, existing.getTargetPageKey())
                .set(ApqpFormReferenceRule::getTargetPath, existing.getTargetPath())
                .set(ApqpFormReferenceRule::getTargetKind, existing.getTargetKind())
                .set(ApqpFormReferenceRule::getRevision, existing.getRevision())
                .set(ApqpFormReferenceRule::getUpdateBy, existing.getUpdateBy())
                .set(ApqpFormReferenceRule::getUpdateTime, LocalDateTime.now()));

        softDeleteChildren(existing.getId());
        persistChildren(existing.getId(), dto);
        flushMaterialization(formTplId);
        writeAudit(formTplId, ruleId, "UPDATE", before, snapshotRuleJson(existing.getId()), LoginUtil.getLoginUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long formTplId, String ruleId) {
        ApqpFormReferenceRule existing = findActiveRule(formTplId, ruleId);
        if (existing == null) {
            throw new MataiException("规则不存在");
        }
        String before = snapshotRuleJson(existing.getId());
        ruleMapper.update(null, new LambdaUpdateWrapper<ApqpFormReferenceRule>()
                .eq(ApqpFormReferenceRule::getId, existing.getId())
                .eq(ApqpFormReferenceRule::getDeleted, 0)
                .set(ApqpFormReferenceRule::getDeleted, 1)
                .set(ApqpFormReferenceRule::getUpdateBy, LoginUtil.getLoginUserId())
                .set(ApqpFormReferenceRule::getUpdateTime, LocalDateTime.now()));
        softDeleteChildren(existing.getId());
        flushMaterialization(formTplId);
        writeAudit(formTplId, ruleId, "DELETE", before, null, LoginUtil.getLoginUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rebuildMaterializedJson(Long formTplId) {
        flushMaterialization(formTplId);
    }

    private void assertFormTplExists(Long formTplId) {
        FormTpl tpl = formTplMapper.selectById(formTplId);
        if (tpl == null || (tpl.getDeleted() != null && tpl.getDeleted() == 1)) {
            throw new MataiException("表单模板不存在");
        }
    }

    private ApqpFormReferenceRule findActiveRule(Long formTplId, String ruleId) {
        return ruleMapper.selectOne(new LambdaQueryWrapper<ApqpFormReferenceRule>()
                .eq(ApqpFormReferenceRule::getFormTplId, formTplId)
                .eq(ApqpFormReferenceRule::getRuleId, ruleId)
                .eq(ApqpFormReferenceRule::getDeleted, 0));
    }

    private void validateRuleId(String ruleId) {
        if (ruleId == null || !RULE_ID_PATTERN.matcher(ruleId).matches()) {
            throw new MataiException("ruleId 须为 1~64 位字母数字下划线或短横线");
        }
    }

    private void validateStructure(Long formTplId, FormReferenceRulePersistDto dto) {
        String rt = dto.getRuleType() == null ? "" : dto.getRuleType().trim();
        if (TYPE_DERIVED.equalsIgnoreCase(rt)) {
            if (dto.getTarget() == null) {
                throw new MataiException("DERIVED 规则必须包含 target");
            }
            assertAllowedPointer(dto.getTarget().getPath(), "target");
            if (dto.getSources() == null || dto.getSources().isEmpty()) {
                throw new MataiException("DERIVED 规则至少 1 个来源");
            }
            if (dto.getTargets() != null && !dto.getTargets().isEmpty()) {
                throw new MataiException("DERIVED 规则不应包含 targets 子表数据");
            }
            if (dto.getSource() != null) {
                throw new MataiException("DERIVED 规则不应包含单数 source");
            }
            for (FormReferenceRulePersistDto.SourceDto s : dto.getSources()) {
                validateSourcePointers(s);
            }
        } else if (TYPE_SHARED.equalsIgnoreCase(rt)) {
            if (dto.getSharedValueKey() == null || dto.getSharedValueKey().isBlank()) {
                throw new MataiException("SHARED_SOURCE 须填写 sharedValueKey");
            }
            if (dto.getSource() == null) {
                throw new MataiException("SHARED_SOURCE 须包含单一 source");
            }
            validateSourcePointers(dto.getSource());
            if (ST_FORM_FIELD.equalsIgnoreCase(normalizeSourceType(dto.getSource().getSourceType()))
                    && (dto.getSource().getPath() == null || dto.getSource().getPath().isBlank())) {
                throw new MataiException("SHARED_SOURCE 的 FORM_FIELD 来源须填写 path");
            }
            if (dto.getTargets() == null || dto.getTargets().isEmpty()) {
                throw new MataiException("SHARED_SOURCE 至少需要 1 个 target");
            }
            for (FormReferenceRulePersistDto.TargetDto t : dto.getTargets()) {
                assertAllowedPointer(t.getPath(), "target");
            }
            if (dto.getTarget() != null) {
                throw new MataiException("SHARED_SOURCE 不应使用 DERIVED 专用 target 字段");
            }
            if (dto.getSources() != null && !dto.getSources().isEmpty()) {
                throw new MataiException("SHARED_SOURCE 请仅使用 source 单对象，勿传 sources 数组");
            }
        } else {
            throw new MataiException("ruleType 仅支持 DERIVED、SHARED_SOURCE");
        }
    }

    private void validateSourcePointers(FormReferenceRulePersistDto.SourceDto s) {
        if (s == null) {
            return;
        }
        String st = s.getSourceType() == null ? ST_FORM_FIELD : s.getSourceType().trim();
        if (ST_FORM_FIELD.equalsIgnoreCase(st)) {
            if (s.getPath() != null && !s.getPath().isBlank()) {
                assertAllowedPointer(s.getPath(), "source");
            }
        }
    }

    private void assertAllowedPointer(String path, String label) {
        if (path == null || path.isBlank()) {
            throw new MataiException(label + " 路径不能为空");
        }
        String p = path.trim();
        if ("/fields".equals(p) || p.startsWith("/fields/") || p.startsWith("/footer/") || p.startsWith("/signoff/")) {
            return;
        }
        throw new MataiException(label + " 路径须为 /fields、/fields/...、/footer/...、/signoff/...");
    }

    private void normalizeOrdinals(FormReferenceRulePersistDto dto) {
        if (dto.getSources() != null) {
            int i = 0;
            for (FormReferenceRulePersistDto.SourceDto s : dto.getSources()) {
                if (s.getOrdinal() == null) {
                    s.setOrdinal(i);
                }
                i++;
            }
            dto.getSources().sort(Comparator.comparingInt(x -> x.getOrdinal() == null ? 0 : x.getOrdinal()));
        }
    }

    private List<FormReferenceRulePersistDto> buildMergedForValidate(Long formTplId,
                                                                       FormReferenceRulePersistDto dto,
                                                                       boolean forUpdate) {
        List<ApqpFormReferenceRule> rows = ruleMapper.selectList(new LambdaQueryWrapper<ApqpFormReferenceRule>()
                .eq(ApqpFormReferenceRule::getFormTplId, formTplId)
                .eq(ApqpFormReferenceRule::getDeleted, 0));
        List<FormReferenceRulePersistDto> merged = new ArrayList<>();
        for (ApqpFormReferenceRule r : rows) {
            if (forUpdate && r.getRuleId().equals(dto.getRuleId())) {
                continue;
            }
            merged.add(toPersistDto(r));
        }
        merged.add(dto);
        return merged;
    }

    private void assertEnabledCount(List<FormReferenceRulePersistDto> merged) {
        long enabledCnt = merged.stream()
                .filter(r -> r.getEnabled() == null || Boolean.TRUE.equals(r.getEnabled()))
                .count();
        if (enabledCnt > MAX_ENABLED_RULES) {
            throw new MataiException("单模板启用规则数不能超过 " + MAX_ENABLED_RULES);
        }
    }

    private void fillEntityFromDto(ApqpFormReferenceRule e, FormReferenceRulePersistDto dto, Long formTplId) {
        e.setFormTplId(formTplId);
        e.setRuleId(dto.getRuleId().trim());
        e.setRuleType(dto.getRuleType().trim().toUpperCase(Locale.ROOT));
        e.setEnabled(dto.getEnabled() == null || dto.getEnabled() ? 1 : 0);
        e.setPriority(dto.getPriority());
        e.setFillMode(dto.getFillMode());
        e.setMergePolicy(dto.getMergePolicy());
        e.setSourceRevisionPolicy(dto.getSourceRevisionPolicy());
        e.setSharedValueKey(dto.getSharedValueKey());
        e.setCardinality(dto.getCardinality());
        e.setSyncMode(dto.getSyncMode());
        e.setDescription(dto.getDescription());
        try {
            e.setMergeOptionsJson(dto.getMergeOptions() == null ? null
                    : objectMapper.writeValueAsString(dto.getMergeOptions()));
        } catch (JsonProcessingException ex) {
            throw new MataiException("mergeOptions 序列化失败");
        }

        if (TYPE_DERIVED.equalsIgnoreCase(dto.getRuleType())) {
            FormReferenceRulePersistDto.TargetDto t = dto.getTarget();
            e.setTargetFormTplId(t.getFormTplId());
            e.setTargetPageKey(t.getPageKey());
            e.setTargetPath(t.getPath());
            e.setTargetKind(t.getKind());
        } else {
            e.setTargetFormTplId(null);
            e.setTargetPageKey(null);
            e.setTargetPath(null);
            e.setTargetKind(null);
        }
    }

    private void persistChildren(Long rulePk, FormReferenceRulePersistDto dto) {
        String rt = dto.getRuleType();
        if (TYPE_DERIVED.equalsIgnoreCase(rt)) {
            for (FormReferenceRulePersistDto.SourceDto s : dto.getSources()) {
                ApqpFormReferenceRuleSource row = new ApqpFormReferenceRuleSource();
                row.setRulePk(rulePk);
                row.setOrdinal(s.getOrdinal() != null ? s.getOrdinal() : 0);
                row.setSourceType(normalizeSourceType(s.getSourceType()));
                row.setFormTplId(s.getFormTplId());
                row.setPageKey(s.getPageKey());
                row.setPath(s.getPath());
                row.setScope(s.getScope());
                row.setPresetKey(s.getPresetKey());
                row.setSourceRevisionPolicy(s.getSourceRevisionPolicy());
                row.setDeleted(0);
                try {
                    row.setStaticValueJson(s.getStaticValue() == null ? null
                            : objectMapper.writeValueAsString(s.getStaticValue()));
                } catch (JsonProcessingException e) {
                    throw new MataiException("staticValue 序列化失败");
                }
                sourceMapper.insert(row);
            }
        } else if (TYPE_SHARED.equalsIgnoreCase(rt)) {
            FormReferenceRulePersistDto.SourceDto s = dto.getSource();
            ApqpFormReferenceRuleSource row = new ApqpFormReferenceRuleSource();
            row.setRulePk(rulePk);
            row.setOrdinal(0);
            row.setSourceType(normalizeSourceType(s.getSourceType()));
            row.setFormTplId(s.getFormTplId());
            row.setPageKey(s.getPageKey());
            row.setPath(s.getPath());
            row.setScope(s.getScope());
            row.setPresetKey(s.getPresetKey());
            row.setSourceRevisionPolicy(s.getSourceRevisionPolicy());
            row.setDeleted(0);
            try {
                row.setStaticValueJson(s.getStaticValue() == null ? null
                        : objectMapper.writeValueAsString(s.getStaticValue()));
            } catch (JsonProcessingException e) {
                throw new MataiException("staticValue 序列化失败");
            }
            sourceMapper.insert(row);
            int ord = 0;
            for (FormReferenceRulePersistDto.TargetDto t : dto.getTargets()) {
                ApqpFormReferenceRuleTarget tr = new ApqpFormReferenceRuleTarget();
                tr.setRulePk(rulePk);
                tr.setOrdinal(ord++);
                tr.setFormTplId(t.getFormTplId());
                tr.setPageKey(t.getPageKey());
                tr.setPath(t.getPath());
                tr.setKind(t.getKind());
                tr.setDeleted(0);
                targetMapper.insert(tr);
            }
        }
    }

    private String normalizeSourceType(String t) {
        if (t == null || t.isBlank()) {
            return ST_FORM_FIELD;
        }
        return t.toUpperCase(Locale.ROOT);
    }

    private void softDeleteChildren(Long rulePk) {
        sourceMapper.update(null, new LambdaUpdateWrapper<ApqpFormReferenceRuleSource>()
                .eq(ApqpFormReferenceRuleSource::getRulePk, rulePk)
                .eq(ApqpFormReferenceRuleSource::getDeleted, 0)
                .set(ApqpFormReferenceRuleSource::getDeleted, 1));
        targetMapper.update(null, new LambdaUpdateWrapper<ApqpFormReferenceRuleTarget>()
                .eq(ApqpFormReferenceRuleTarget::getRulePk, rulePk)
                .eq(ApqpFormReferenceRuleTarget::getDeleted, 0)
                .set(ApqpFormReferenceRuleTarget::getDeleted, 1));
    }

    private void flushMaterialization(Long formTplId) {
        FormTplMeta meta = formTplMetaMapper.selectOne(new LambdaQueryWrapper<FormTplMeta>()
                .eq(FormTplMeta::getFormTplId, formTplId));
        if (meta == null) {
            throw new MataiException("未找到 apqp_form_tpl_meta 记录，无法物化 reference_rules_json，请先维护模板元数据");
        }
        String json;
        try {
            json = buildMaterializedJson(formTplId);
        } catch (JsonProcessingException e) {
            log.error("物化引用规则 JSON 失败 formTplId={}", formTplId, e);
            throw new MataiException("物化引用规则失败");
        }
        formTplMetaMapper.update(null, new LambdaUpdateWrapper<FormTplMeta>()
                .eq(FormTplMeta::getFormTplId, formTplId)
                .set(FormTplMeta::getReferenceRulesJson, json));
        writeAudit(formTplId, null, "MATERIALIZE", null, json, LoginUtil.getLoginUserId());
    }

    private String buildMaterializedJson(Long formTplId) throws JsonProcessingException {
        List<ApqpFormReferenceRule> list = ruleMapper.selectList(new LambdaQueryWrapper<ApqpFormReferenceRule>()
                .eq(ApqpFormReferenceRule::getFormTplId, formTplId)
                .eq(ApqpFormReferenceRule::getDeleted, 0)
                .eq(ApqpFormReferenceRule::getEnabled, 1)
                .orderByAsc(ApqpFormReferenceRule::getPriority)
                .orderByAsc(ApqpFormReferenceRule::getRuleId));
        List<FormReferenceRule> rules = new ArrayList<>();
        for (ApqpFormReferenceRule e : list) {
            rules.add(toJsonRule(e));
        }
        return objectMapper.writeValueAsString(rules);
    }

    private FormReferenceRule toJsonRule(ApqpFormReferenceRule e) {
        FormReferenceRule r = new FormReferenceRule();
        r.setRuleId(e.getRuleId());
        r.setRuleType(e.getRuleType());
        r.setPriority(e.getPriority());
        r.setFillMode(e.getFillMode());
        r.setMergePolicy(e.getMergePolicy());
        r.setSourceRevisionPolicy(e.getSourceRevisionPolicy());
        r.setSharedValueKey(e.getSharedValueKey());
        r.setCardinality(e.getCardinality());
        r.setSyncMode(e.getSyncMode());
        r.setDescription(e.getDescription());
        if (e.getMergeOptionsJson() != null && !e.getMergeOptionsJson().isBlank()) {
            try {
                r.setMergeOptions(objectMapper.readValue(e.getMergeOptionsJson(), FormReferenceRule.MergeOptions.class));
            } catch (JsonProcessingException ex) {
                r.setMergeOptions(null);
            }
        }
        String rt = e.getRuleType();
        if (TYPE_DERIVED.equalsIgnoreCase(nullToEmpty(rt))) {
            FormReferenceRule.TargetRef t = new FormReferenceRule.TargetRef();
            t.setFormTplId(e.getTargetFormTplId());
            t.setPageKey(e.getTargetPageKey());
            t.setPath(e.getTargetPath());
            t.setKind(e.getTargetKind());
            r.setTarget(t);
            r.setSources(loadSourceRefs(e.getId()));
        } else if (TYPE_SHARED.equalsIgnoreCase(nullToEmpty(rt))) {
            List<ApqpFormReferenceRuleSource> srcs = loadSources(e.getId());
            if (!srcs.isEmpty()) {
                r.setSource(toSourceRef(srcs.get(0)));
            }
            r.setTargets(loadTargetRefs(e.getId()));
        }
        return r;
    }

    private List<FormReferenceRule.SourceRef> loadSourceRefs(Long rulePk) {
        return loadSources(rulePk).stream().map(this::toSourceRef).collect(Collectors.toList());
    }

    private List<ApqpFormReferenceRuleSource> loadSources(Long rulePk) {
        return sourceMapper.selectList(new LambdaQueryWrapper<ApqpFormReferenceRuleSource>()
                .eq(ApqpFormReferenceRuleSource::getRulePk, rulePk)
                .eq(ApqpFormReferenceRuleSource::getDeleted, 0)
                .orderByAsc(ApqpFormReferenceRuleSource::getOrdinal));
    }

    private List<FormReferenceRule.TargetRef> loadTargetRefs(Long rulePk) {
        List<ApqpFormReferenceRuleTarget> rows = targetMapper.selectList(new LambdaQueryWrapper<ApqpFormReferenceRuleTarget>()
                .eq(ApqpFormReferenceRuleTarget::getRulePk, rulePk)
                .eq(ApqpFormReferenceRuleTarget::getDeleted, 0)
                .orderByAsc(ApqpFormReferenceRuleTarget::getOrdinal));
        List<FormReferenceRule.TargetRef> list = new ArrayList<>();
        for (ApqpFormReferenceRuleTarget t : rows) {
            FormReferenceRule.TargetRef ref = new FormReferenceRule.TargetRef();
            ref.setFormTplId(t.getFormTplId());
            ref.setPageKey(t.getPageKey());
            ref.setPath(t.getPath());
            ref.setKind(t.getKind());
            list.add(ref);
        }
        return list;
    }

    private FormReferenceRule.SourceRef toSourceRef(ApqpFormReferenceRuleSource s) {
        FormReferenceRule.SourceRef ref = new FormReferenceRule.SourceRef();
        ref.setSourceType(s.getSourceType());
        ref.setFormTplId(s.getFormTplId());
        ref.setPageKey(s.getPageKey());
        ref.setPath(s.getPath());
        ref.setScope(s.getScope());
        ref.setPresetKey(s.getPresetKey());
        ref.setSourceRevisionPolicy(s.getSourceRevisionPolicy());
        if (s.getStaticValueJson() != null && !s.getStaticValueJson().isBlank()) {
            try {
                ref.setStaticValue(objectMapper.readValue(s.getStaticValueJson(), Object.class));
            } catch (JsonProcessingException e) {
                ref.setStaticValue(s.getStaticValueJson());
            }
        }
        return ref;
    }

    private FormReferenceRuleVo toVo(ApqpFormReferenceRule e) {
        FormReferenceRulePersistDto dto = toPersistDto(e);
        FormReferenceRuleVo vo = new FormReferenceRuleVo();
        copyDtoToVo(dto, vo);
        vo.setId(e.getId());
        return vo;
    }

    private void copyDtoToVo(FormReferenceRulePersistDto src, FormReferenceRuleVo dest) {
        dest.setRuleId(src.getRuleId());
        dest.setRuleType(src.getRuleType());
        dest.setEnabled(src.getEnabled());
        dest.setPriority(src.getPriority());
        dest.setFillMode(src.getFillMode());
        dest.setMergePolicy(src.getMergePolicy());
        dest.setMergeOptions(src.getMergeOptions());
        dest.setSourceRevisionPolicy(src.getSourceRevisionPolicy());
        dest.setSharedValueKey(src.getSharedValueKey());
        dest.setCardinality(src.getCardinality());
        dest.setSyncMode(src.getSyncMode());
        dest.setDescription(src.getDescription());
        dest.setTarget(src.getTarget());
        dest.setSources(src.getSources());
        dest.setSource(src.getSource());
        dest.setTargets(src.getTargets());
        dest.setRevision(src.getRevision());
    }

    private FormReferenceRulePersistDto toPersistDto(ApqpFormReferenceRule e) {
        FormReferenceRulePersistDto dto = new FormReferenceRulePersistDto();
        dto.setRuleId(e.getRuleId());
        dto.setRuleType(e.getRuleType());
        dto.setEnabled(e.getEnabled() != null && e.getEnabled() == 1);
        dto.setPriority(e.getPriority());
        dto.setFillMode(e.getFillMode());
        dto.setMergePolicy(e.getMergePolicy());
        dto.setSourceRevisionPolicy(e.getSourceRevisionPolicy());
        dto.setSharedValueKey(e.getSharedValueKey());
        dto.setCardinality(e.getCardinality());
        dto.setSyncMode(e.getSyncMode());
        dto.setDescription(e.getDescription());
        dto.setRevision(e.getRevision());
        if (e.getMergeOptionsJson() != null && !e.getMergeOptionsJson().isBlank()) {
            try {
                dto.setMergeOptions(objectMapper.readValue(e.getMergeOptionsJson(), FormReferenceRulePersistDto.MergeOptionsDto.class));
            } catch (JsonProcessingException ignored) {
                dto.setMergeOptions(null);
            }
        }
        if (TYPE_DERIVED.equalsIgnoreCase(e.getRuleType())) {
            FormReferenceRulePersistDto.TargetDto t = new FormReferenceRulePersistDto.TargetDto();
            t.setFormTplId(e.getTargetFormTplId());
            t.setPageKey(e.getTargetPageKey());
            t.setPath(e.getTargetPath());
            t.setKind(e.getTargetKind());
            dto.setTarget(t);
            List<FormReferenceRulePersistDto.SourceDto> sources = new ArrayList<>();
            for (ApqpFormReferenceRuleSource s : loadSources(e.getId())) {
                sources.add(toSourceDto(s));
            }
            dto.setSources(sources);
        } else if (TYPE_SHARED.equalsIgnoreCase(e.getRuleType())) {
            List<ApqpFormReferenceRuleSource> srcs = loadSources(e.getId());
            if (!srcs.isEmpty()) {
                dto.setSource(toSourceDto(srcs.get(0)));
            }
            List<FormReferenceRulePersistDto.TargetDto> targets = new ArrayList<>();
            List<ApqpFormReferenceRuleTarget> trs = targetMapper.selectList(new LambdaQueryWrapper<ApqpFormReferenceRuleTarget>()
                    .eq(ApqpFormReferenceRuleTarget::getRulePk, e.getId())
                    .eq(ApqpFormReferenceRuleTarget::getDeleted, 0)
                    .orderByAsc(ApqpFormReferenceRuleTarget::getOrdinal));
            for (ApqpFormReferenceRuleTarget tr : trs) {
                FormReferenceRulePersistDto.TargetDto td = new FormReferenceRulePersistDto.TargetDto();
                td.setFormTplId(tr.getFormTplId());
                td.setPageKey(tr.getPageKey());
                td.setPath(tr.getPath());
                td.setKind(tr.getKind());
                targets.add(td);
            }
            dto.setTargets(targets);
        }
        return dto;
    }

    private FormReferenceRulePersistDto.SourceDto toSourceDto(ApqpFormReferenceRuleSource s) {
        FormReferenceRulePersistDto.SourceDto dto = new FormReferenceRulePersistDto.SourceDto();
        dto.setOrdinal(s.getOrdinal());
        dto.setSourceType(s.getSourceType());
        dto.setFormTplId(s.getFormTplId());
        dto.setPageKey(s.getPageKey());
        dto.setPath(s.getPath());
        dto.setScope(s.getScope());
        dto.setPresetKey(s.getPresetKey());
        dto.setSourceRevisionPolicy(s.getSourceRevisionPolicy());
        if (s.getStaticValueJson() != null && !s.getStaticValueJson().isBlank()) {
            try {
                dto.setStaticValue(objectMapper.readValue(s.getStaticValueJson(), Object.class));
            } catch (JsonProcessingException e) {
                dto.setStaticValue(s.getStaticValueJson());
            }
        }
        return dto;
    }

    private String snapshotRuleJson(Long rulePk) {
        ApqpFormReferenceRule e = ruleMapper.selectById(rulePk);
        if (e == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(toJsonRule(e));
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    private void writeAudit(Long formTplId, String ruleId, String action, String beforeJson, String afterJson, Long operatorId) {
        ApqpFormReferenceRuleAudit a = new ApqpFormReferenceRuleAudit();
        a.setFormTplId(formTplId);
        a.setAction(action);
        a.setRuleId(ruleId);
        a.setBeforeJson(beforeJson);
        a.setAfterJson(afterJson);
        a.setOperatorId(operatorId);
        auditMapper.insert(a);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
