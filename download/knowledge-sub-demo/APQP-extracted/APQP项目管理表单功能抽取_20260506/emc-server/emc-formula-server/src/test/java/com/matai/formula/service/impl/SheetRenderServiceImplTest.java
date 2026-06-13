package com.matai.formula.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetCellView;
import com.matai.formula.pojo.vo.sheet.SheetFormView;
import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.pojo.vo.sheet.TemplateSheet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SheetRenderServiceImplTest {

    private final TemplateRepositoryImpl repository = new TemplateRepositoryImpl(new ObjectMapper());
    private final SheetRenderServiceImpl renderService = new SheetRenderServiceImpl();

    @Test
    void shouldRenderBoundValueIntoSheetCell() {
        TemplateSheet template = repository.loadTemplate("market_research_report");
        TemplateBinding binding = repository.loadBinding("market_research_report");

        FormDocument document = new FormDocument();
        document.setPageKey("market_research_report");
        document.getFields().put("researchTopic", "测试课题");
        document.getFields().put("submitDept", "研发中心");
        document.getFooter().setFileCode("ZL-CX-06B-01");
        document.getFooter().setTplVersion("01");
        document.getFooter().setFileCodeVersion("ZL-CX-06B-01/01");
        document.getFooter().setRetentionYears(16);
        document.getFooter().setRemark("备注");

        SheetFormView view = renderService.render(template, binding, document);

        SheetCellView topicCell = view.getCells().stream()
                .filter(cell -> cell.getRow() == 3 && cell.getCol() == 2)
                .findFirst()
                .orElseThrow();
        Assertions.assertEquals("测试课题", topicCell.getValue());
    }
}
