package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "样品数据对比结果")
public class CompareResultBo {
    @Schema(description = "样品A编号") private String sampleACode;
    @Schema(description = "样品B编号") private String sampleBCode;
    @Schema(description = "逐项对比明细") private List<CompareItem> items;
    @Schema(description = "综合结论") private String conclusion;

    @Data
    @Schema(description = "对比明细项")
    public static class CompareItem {
        @Schema(description = "测试项目") private String testProject;
        @Schema(description = "单位") private String unit;
        @Schema(description = "样品A实测值") private String valueA;
        @Schema(description = "样品B实测值") private String valueB;
        @Schema(description = "差异百分比") private String diffPercent;
        @Schema(description = "优势方：A/B/平") private String advantage;
    }
}
