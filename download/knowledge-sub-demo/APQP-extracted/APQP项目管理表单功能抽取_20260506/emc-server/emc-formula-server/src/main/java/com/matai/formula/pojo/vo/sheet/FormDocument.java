package com.matai.formula.pojo.vo.sheet;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 标准化表单文档
 */
@Data
@Schema(description = "标准化表单文档")
public class FormDocument {

    @Schema(description = "页面标识")
    private String pageKey;

    @Schema(description = "表单实例ID")
    private Long formId;

    @Schema(description = "模板版本")
    private String templateVersion;

    @Schema(description = "业务字段")
    private Map<String, Object> fields = new LinkedHashMap<>();

    @Schema(description = "签核字段")
    private Map<String, SignoffValue> signoff = new LinkedHashMap<>();

    @Schema(description = "页脚信息")
    private FooterValue footer = new FooterValue();

    /**
     * 标准页单元格覆盖（1-based 行_列，如 3_5 表示第 3 行第 5 列锚格；合并格仅写左上角）。
     * 在绑定字段渲染之后应用，用于「整表按格编辑」持久化。
     */
    @Schema(description = "标准页单元格覆盖（键：行_列）")
    private Map<String, String> sheetOverrides = new LinkedHashMap<>();

    @Data
    public static class SignoffValue {
        private String name;
        private String date;
    }

    @Data
    public static class FooterValue {
        private String fileCode;
        private String tplVersion;
        private String fileCodeVersion;
        private Integer retentionYears;
        private String remark;
    }
}
