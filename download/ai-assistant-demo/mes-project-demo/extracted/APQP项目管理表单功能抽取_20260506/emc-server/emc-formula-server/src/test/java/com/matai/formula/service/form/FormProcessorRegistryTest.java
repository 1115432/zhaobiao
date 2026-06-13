package com.matai.formula.service.form;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetFormView;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

class FormProcessorRegistryTest {

    @Test
    void shouldReturnSpecificProcessorFirst() {
        FormProcessor generic = new StubProcessor("*");
        FormProcessor specific = new StubProcessor("market_research_report");
        FormProcessorRegistry registry = new FormProcessorRegistry(List.of(generic, specific));

        Assertions.assertSame(specific, registry.get("market_research_report"));
        Assertions.assertSame(generic, registry.get("unknown_page"));
    }

    private static class StubProcessor implements FormProcessor {
        private final String pageKey;

        private StubProcessor(String pageKey) {
            this.pageKey = pageKey;
        }

        @Override
        public boolean supports(String key) {
            return pageKey.equals(key) || "*".equals(pageKey);
        }

        @Override
        public String pageKey() {
            return pageKey;
        }

        @Override
        public FormDocument loadDocument(ProjectForm form, Integer revision) {
            return new FormDocument();
        }

        @Override
        public FormDocument normalizeForSave(ProjectForm form, Map<String, Object> requestData) {
            return new FormDocument();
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
            return Map.of();
        }
    }
}
