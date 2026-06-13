package com.matai.formula.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.dao.CustomerMapper;
import com.matai.formula.dao.FormTplMetaMapper;
import com.matai.formula.dao.ProjectFormMapper;
import com.matai.formula.dao.ProjectMapper;
import com.matai.formula.pojo.entity.FormTplMeta;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ProjectFormSnapshot;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.IProjectFormSnapshotService;
import com.matai.formula.service.ITemplateRepository;
import com.matai.formula.service.form.FormDocumentLegacyConverter;
import com.matai.formula.service.form.FormProcessorRegistry;
import com.matai.formula.service.reference.FormReferenceResolveResult;
import com.matai.formula.service.reference.FormReferenceRule;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

public class FormReferenceResolveServiceImplTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldResolveCrossFormChainRecursively() throws JsonProcessingException {
        ProjectForm currentForm = buildForm(1L, 100L, 101L, "form_a", "{}");
        ProjectForm middleForm = buildForm(2L, 100L, 102L, "form_b", "{}");
        ProjectForm sourceForm = buildForm(3L, 100L, 103L, "form_c", "{\"c\":\"CHAIN-VALUE\"}");

        FormReferenceRule topRule = new FormReferenceRule();
        topRule.setRuleId("rule-a");
        topRule.setRuleType("DERIVED");
        topRule.setTarget(target(101L, "form_a", "/fields/a"));
        topRule.setSources(List.of(source(102L, "form_b", "/fields/b")));

        FormReferenceRule middleRule = new FormReferenceRule();
        middleRule.setRuleId("rule-b");
        middleRule.setRuleType("DERIVED");
        middleRule.setTarget(target(102L, "form_b", "/fields/b"));
        middleRule.setSources(List.of(source(103L, "form_c", "/fields/c")));

        FormReferenceResolveServiceImpl service = new FormReferenceResolveServiceImpl(
                projectFormMapper(List.of(currentForm, middleForm, sourceForm)),
                emptyMapper(ProjectMapper.class),
                emptyMapper(CustomerMapper.class),
                formTplMetaMapper(List.of(
                        meta(101L, "form_a", topRule),
                        meta(102L, "form_b", middleRule)
                )),
                snapshotService(null, null),
                formTplMetaService(),
                templateRepository(),
                new FormProcessorRegistry(List.of()),
                new FormDocumentLegacyConverter(),
                objectMapper
        );

        FormDocument currentDocument = new FormDocument();
        currentDocument.setFormId(currentForm.getId());
        currentDocument.setPageKey(currentForm.getPageKey());

        FormReferenceResolveResult result = service.resolve(currentForm, null, currentDocument, null);

        Assertions.assertEquals("CHAIN-VALUE", result.getDocument().getFields().get("a"));
        Assertions.assertTrue(result.getReferenceWarnings().isEmpty());
    }

    @Test
    void shouldPreferLatestSnapshotWhenPolicyRequestsIt() throws JsonProcessingException {
        ProjectForm currentForm = buildForm(11L, 200L, 201L, "form_target", "{}");
        ProjectForm sourceForm = buildForm(12L, 200L, 202L, "form_source", "{\"b\":\"CURRENT\"}");

        FormReferenceRule rule = new FormReferenceRule();
        rule.setRuleId("latest-snapshot");
        rule.setRuleType("DERIVED");
        rule.setSourceRevisionPolicy("LATEST_SNAPSHOT_OR_CURRENT");
        rule.setTarget(target(201L, "form_target", "/fields/a"));
        rule.setSources(List.of(source(202L, "form_source", "/fields/b")));

        ProjectFormSnapshot latestSnapshot = new ProjectFormSnapshot();
        latestSnapshot.setProjectFormId(sourceForm.getId());
        latestSnapshot.setRevision(7);
        latestSnapshot.setFormContent("{\"b\":\"SNAPSHOT\"}");

        FormReferenceResolveServiceImpl service = new FormReferenceResolveServiceImpl(
                projectFormMapper(List.of(currentForm, sourceForm)),
                emptyMapper(ProjectMapper.class),
                emptyMapper(CustomerMapper.class),
                formTplMetaMapper(List.of(meta(201L, "form_target", rule))),
                snapshotService(latestSnapshot, null),
                formTplMetaService(),
                templateRepository(),
                new FormProcessorRegistry(List.of()),
                new FormDocumentLegacyConverter(),
                objectMapper
        );

        FormDocument currentDocument = new FormDocument();
        currentDocument.setFormId(currentForm.getId());
        currentDocument.setPageKey(currentForm.getPageKey());

        FormReferenceResolveResult result = service.resolve(currentForm, null, currentDocument, null);

        Assertions.assertEquals("SNAPSHOT", result.getDocument().getFields().get("a"));
        Assertions.assertTrue(result.getReferenceWarnings().isEmpty());
    }

    private ProjectForm buildForm(Long id, Long projectId, Long formTplId, String pageKey, String formContent) {
        ProjectForm form = new ProjectForm();
        form.setId(id);
        form.setProjectId(projectId);
        form.setFormTplId(formTplId);
        form.setPageKey(pageKey);
        form.setFormName(pageKey);
        form.setFormContent(formContent);
        return form;
    }

    private FormTplMeta meta(Long formTplId, String pageKey, FormReferenceRule... rules) throws JsonProcessingException {
        FormTplMeta meta = new FormTplMeta();
        meta.setFormTplId(formTplId);
        meta.setPageKey(pageKey);
        meta.setReferenceRulesJson(objectMapper.writeValueAsString(List.of(rules)));
        return meta;
    }

    private FormReferenceRule.SourceRef source(Long formTplId, String pageKey, String path) {
        FormReferenceRule.SourceRef source = new FormReferenceRule.SourceRef();
        source.setFormTplId(formTplId);
        source.setPageKey(pageKey);
        source.setPath(path);
        source.setSourceType("FORM_FIELD");
        return source;
    }

    private FormReferenceRule.TargetRef target(Long formTplId, String pageKey, String path) {
        FormReferenceRule.TargetRef target = new FormReferenceRule.TargetRef();
        target.setFormTplId(formTplId);
        target.setPageKey(pageKey);
        target.setPath(path);
        target.setKind("FIELD");
        return target;
    }

    private ProjectFormMapper projectFormMapper(List<ProjectForm> forms) {
        return proxy(ProjectFormMapper.class, method -> {
            if ("selectList".equals(method)) {
                return forms;
            }
            return null;
        });
    }

    private FormTplMetaMapper formTplMetaMapper(List<FormTplMeta> metas) {
        return proxy(FormTplMetaMapper.class, method -> {
            if ("selectList".equals(method)) {
                return metas;
            }
            return null;
        });
    }

    private IProjectFormSnapshotService snapshotService(ProjectFormSnapshot latestSnapshot,
                                                        ProjectFormSnapshot revisionSnapshot) {
        return new IProjectFormSnapshotService() {
            @Override
            public void saveSnapshot(ProjectForm form, String formContent, String templateVersion, String snapshotType) {
            }

            @Override
            public ProjectFormSnapshot getLatestByRevision(Long projectFormId, Integer revision) {
                return revisionSnapshot;
            }

            @Override
            public ProjectFormSnapshot getLatest(Long projectFormId) {
                return latestSnapshot;
            }
        };
    }

    private IFormTplMetaService formTplMetaService() {
        return new IFormTplMetaService() {
            @Override
            public com.matai.formula.pojo.vo.FormMetaVO getPreviewMeta(Long formTplId) {
                return null;
            }

            @Override
            public com.matai.formula.pojo.vo.FormMetaVO getPreviewMetaByPageKey(String pageKey) {
                return null;
            }

            @Override
            public boolean hasPreviewMeta(Long formTplId) {
                return false;
            }
        };
    }

    private ITemplateRepository templateRepository() {
        return new ITemplateRepository() {
            @Override
            public boolean supports(String pageKey) {
                return false;
            }

            @Override
            public com.matai.formula.pojo.vo.sheet.TemplateDescriptor loadDescriptor(String pageKey) {
                return null;
            }

            @Override
            public com.matai.formula.pojo.vo.sheet.TemplateSheet loadTemplate(String pageKey) {
                return null;
            }

            @Override
            public com.matai.formula.pojo.vo.sheet.TemplateBinding loadBinding(String pageKey) {
                return null;
            }

            @Override
            public List<com.matai.formula.pojo.vo.sheet.TemplateDescriptor> listDescriptors() {
                return List.of();
            }
        };
    }

    private <T> T emptyMapper(Class<T> type) {
        return proxy(type, method -> null);
    }

    @SuppressWarnings("unchecked")
    private <T> T proxy(Class<T> type, MethodHandler handler) {
        return (T) Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[]{type},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("toString".equals(name)) {
                        return type.getSimpleName() + "Proxy";
                    }
                    if ("hashCode".equals(name)) {
                        return System.identityHashCode(proxy);
                    }
                    if ("equals".equals(name)) {
                        return proxy == args[0];
                    }
                    return handler.invoke(name);
                }
        );
    }

    @FunctionalInterface
    private interface MethodHandler {
        Object invoke(String methodName);
    }
}
