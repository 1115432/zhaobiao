package com.matai.formula.service.form;

import com.matai.core.exception.MataiException;
import com.matai.formula.pojo.vo.sheet.FormDocument;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

class PageFormValidatorTest {

    @Test
    void marketResearchValidatorShouldRejectEmptySummary() {
        MarketResearchFormValidator validator = new MarketResearchFormValidator();
        FormDocument document = new FormDocument();
        document.getFields().put("rdSuggestion", "建议");

        Assertions.assertThrows(MataiException.class, () -> validator.validate(document));
    }

    @Test
    void manufacturingFeasibilityValidatorShouldRejectEmptyConclusion() {
        ManufacturingFeasibilityFormValidator validator = new ManufacturingFeasibilityFormValidator();
        FormDocument document = new FormDocument();
        document.getFields().put("techAnalysisContent", "分析");

        Assertions.assertThrows(MataiException.class, () -> validator.validate(document));
    }

    @Test
    void projectApplicationValidatorShouldAcceptNonEmptyTable() {
        ProjectApplicationFormValidator validator = new ProjectApplicationFormValidator();
        FormDocument document = new FormDocument();
        document.getFields().put("devRequirementContent", "开发要求");
        document.getFields().put("devAnalysisTable", List.of(Map.of("item", "技术", "requirement", "满足")));

        Assertions.assertDoesNotThrow(() -> validator.validate(document));
    }
}
