package com.matai.formula.service.form;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.TemplateDescriptor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

class GenericLegacyFormContentAdapterTest {

    @Test
    void shouldAdaptLegacySignoffAndFooterValues() {
        GenericLegacyFormContentAdapter adapter = new GenericLegacyFormContentAdapter();

        ProjectForm form = new ProjectForm();
        form.setId(1L);
        form.setPageKey("market_research_report");

        FormMetaVO meta = new FormMetaVO();
        FormMetaVO.FormFooterVO footer = new FormMetaVO.FormFooterVO();
        footer.setRetentionYears(16);
        footer.setRemark("备注");
        meta.setFooter(footer);

        FormMetaVO.FormFieldVO signoffField = new FormMetaVO.FormFieldVO();
        signoffField.setKey("drafter");
        signoffField.setType("signoff");
        FormMetaVO.FormSectionVO section = new FormMetaVO.FormSectionVO();
        section.setFields(List.of(signoffField));
        meta.setSections(List.of(section));

        TemplateDescriptor descriptor = new TemplateDescriptor();
        descriptor.setPageKey("market_research_report");
        descriptor.setFileCode("ZL-CX-06B-01");
        descriptor.setTplVersion("01");

        FormDocument document = adapter.adapt(form, Map.of(
                "drafter_name", "张三",
                "drafter_date", "2026-03-19",
                "_footer_retentionYears", 20
        ), meta, descriptor);

        Assertions.assertEquals("张三", document.getSignoff().get("drafter").getName());
        Assertions.assertEquals(20, document.getFooter().getRetentionYears());
        Assertions.assertEquals("ZL-CX-06B-01/01", document.getFooter().getFileCodeVersion());
    }
}
