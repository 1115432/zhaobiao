package com.matai.formula.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.pojo.vo.sheet.TemplateDescriptor;
import com.matai.formula.pojo.vo.sheet.TemplateSheet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TemplateRepositoryImplTest {

    private final TemplateRepositoryImpl repository = new TemplateRepositoryImpl(new ObjectMapper());

    @Test
    void shouldLoadManifestDescriptor() {
        TemplateDescriptor descriptor = repository.loadDescriptor("market_research_report");
        Assertions.assertEquals("market_research_report", descriptor.getPageKey());
        Assertions.assertEquals("01", descriptor.getTplVersion());
        Assertions.assertTrue(descriptor.getTemplate().endsWith(".template.json"));
    }

    @Test
    void shouldLoadTemplateAndBinding() {
        TemplateSheet template = repository.loadTemplate("manufacturing_feasibility");
        TemplateBinding binding = repository.loadBinding("manufacturing_feasibility");

        Assertions.assertNotNull(template.getSheetData());
        Assertions.assertTrue(template.getSheetData().getMaxRow() > 0);
        Assertions.assertFalse(binding.getBindings().isEmpty());
    }
}
