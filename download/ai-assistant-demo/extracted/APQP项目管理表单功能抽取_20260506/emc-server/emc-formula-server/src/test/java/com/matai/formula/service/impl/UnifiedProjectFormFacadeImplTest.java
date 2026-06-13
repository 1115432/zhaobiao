package com.matai.formula.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.dao.ProjectFormMapper;
import com.matai.formula.dao.ProjectMapper;
import com.matai.formula.dao.ProjectStageMapper;
import com.matai.formula.dao.ReviewTaskMapper;
import com.matai.formula.pojo.entity.Project;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ProjectFormSnapshot;
import com.matai.formula.pojo.entity.ProjectStage;
import com.matai.formula.pojo.vo.ProjectFormDetailVo;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetFormView;
import com.matai.formula.service.IFormReferenceResolveService;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.IProjectFormSnapshotService;
import com.matai.formula.service.ITemplateRepository;
import com.matai.formula.service.form.FormProcessor;
import com.matai.formula.service.form.FormProcessorRegistry;
import com.matai.formula.service.form.PageFormValidatorRegistry;
import com.matai.formula.service.reference.FormReferenceResolveResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;

public class UnifiedProjectFormFacadeImplTest {

    @Test
    void shouldRefreshDerivedSheetFieldsAfterReferenceResolve() {
        ProjectForm form = new ProjectForm();
        form.setId(101L);
        form.setProjectId(201L);
        form.setProjectStageId(301L);
        form.setFormTplId(401L);
        form.setFormName("新产品制造可行性报告");
        form.setPageKey("manufacturing_feasibility");

        Project project = new Project();
        project.setId(201L);
        project.setProjectName("项目A");

        ProjectStage stage = new ProjectStage();
        stage.setId(301L);
        stage.setStageName("1");

        StubProcessor processor = new StubProcessor();
        UnifiedProjectFormFacadeImpl facade = new UnifiedProjectFormFacadeImpl(
                projectFormMapper(form),
                projectStageMapper(stage),
                projectMapper(project),
                emptyMapper(ReviewTaskMapper.class),
                formTplMetaService(),
                snapshotService(),
                templateRepository(),
                new FormProcessorRegistry(List.of(processor)),
                new PageFormValidatorRegistry(List.of()),
                referenceResolveService(),
                new ObjectMapper()
        );

        ProjectFormDetailVo detail = facade.load(101L, null);

        Assertions.assertEquals("行业/国家标准：SJ/T 11197-2013", detail.getFormDocument().getFields().get("standardsContent"));
        Assertions.assertEquals("行业/国家标准：SJ/T 11197-2013", detail.getFormDocument().getFields().get("_sheet_standardsBlock"));
        Assertions.assertTrue(processor.afterReferenceResolvedCalled);
    }

    private ProjectFormMapper projectFormMapper(ProjectForm form) {
        return proxy(ProjectFormMapper.class, method -> {
            if ("selectOne".equals(method)) {
                return form;
            }
            return null;
        });
    }

    private ProjectStageMapper projectStageMapper(ProjectStage stage) {
        return proxy(ProjectStageMapper.class, method -> {
            if ("selectOne".equals(method)) {
                return stage;
            }
            return null;
        });
    }

    private ProjectMapper projectMapper(Project project) {
        return proxy(ProjectMapper.class, method -> {
            if ("selectOne".equals(method)) {
                return project;
            }
            return null;
        });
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

    private IProjectFormSnapshotService snapshotService() {
        return new IProjectFormSnapshotService() {
            @Override
            public void saveSnapshot(ProjectForm form, String formContent, String templateVersion, String snapshotType) {
            }

            @Override
            public ProjectFormSnapshot getLatestByRevision(Long projectFormId, Integer revision) {
                return null;
            }

            @Override
            public ProjectFormSnapshot getLatest(Long projectFormId) {
                return null;
            }
        };
    }

    private ITemplateRepository templateRepository() {
        return new ITemplateRepository() {
            @Override
            public boolean supports(String pageKey) {
                return true;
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

    private IFormReferenceResolveService referenceResolveService() {
        return (currentForm, revision, currentDocument, formMeta) -> {
            currentDocument.getFields().put("standardsContent", "行业/国家标准：SJ/T 11197-2013");
            FormReferenceResolveResult result = new FormReferenceResolveResult();
            result.setDocument(currentDocument);
            result.setFormMeta(formMeta);
            return result;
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

    private interface MethodHandler {
        Object invoke(String methodName);
    }

    private static class StubProcessor implements FormProcessor {
        private boolean afterReferenceResolvedCalled;

        @Override
        public boolean supports(String pageKey) {
            return "manufacturing_feasibility".equals(pageKey);
        }

        @Override
        public String pageKey() {
            return "manufacturing_feasibility";
        }

        @Override
        public FormDocument loadDocument(ProjectForm form, Integer revision) {
            FormDocument document = new FormDocument();
            document.setFormId(form.getId());
            document.setPageKey(form.getPageKey());
            document.setTemplateVersion("01");
            return document;
        }

        @Override
        public FormDocument normalizeForSave(ProjectForm form, Map<String, Object> requestData) {
            return loadDocument(form, null);
        }

        @Override
        public FormDocument afterReferenceResolved(ProjectForm form, FormDocument document) {
            afterReferenceResolvedCalled = true;
            document.getFields().put("_sheet_standardsBlock", document.getFields().get("standardsContent"));
            return document;
        }

        @Override
        public void validate(ProjectForm form, FormDocument document) {
        }

        @Override
        public SheetFormView render(ProjectForm form, FormDocument document) {
            return new SheetFormView();
        }

        @Override
        public Map<String, Object> toLegacyFormContent(FormDocument document) {
            return Map.of(
                    "standardsContent", document.getFields().get("standardsContent"),
                    "_sheet_standardsBlock", document.getFields().get("_sheet_standardsBlock")
            );
        }
    }
}
