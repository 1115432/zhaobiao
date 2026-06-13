package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 表单预览元数据视图对象
 *
 * @author AI
 * @date 2026-01-15
 */
@Data
@Schema(description = "表单预览元数据视图对象")
public class FormMetaVO {

    @Schema(description = "表单模板ID")
    private Long id;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "文件编号")
    private String fileCode;

    @Schema(description = "模板版本")
    private String tplVersion;

    @Schema(description = "页面标识")
    private String pageKey;

    @Schema(description = "表单分组列表")
    private List<FormSectionVO> sections;

    @Schema(description = "页脚信息")
    private FormFooterVO footer;

    /**
     * 表单分组视图对象
     */
    @Data
    @Schema(description = "表单分组视图对象")
    public static class FormSectionVO {

        @Schema(description = "分组ID")
        private String id;

        @Schema(description = "编号前缀，如A、B、C")
        private String prefix;

        @Schema(description = "分组标题")
        private String title;

        @Schema(description = "排序")
        private Integer order;

        @Schema(description = "布局方式：vertical/grid")
        private String layout;

        @Schema(description = "grid布局列数")
        private Integer columns;

        @Schema(description = "字段列表")
        private List<FormFieldVO> fields;
    }

    /**
     * 表单字段视图对象
     */
    @Data
    @Schema(description = "表单字段视图对象")
    public static class FormFieldVO {

        @Schema(description = "字段key")
        private String key;

        @Schema(description = "字段标签")
        private String label;

        @Schema(description = "字段类型：text/textarea/richtext/date/number/boolean/select/department/user/signoff/table/static_text/attachment/tristate")
        private String type;

        @Schema(description = "是否必填")
        private Boolean required;

        @Schema(description = "占位提示")
        private String placeholder;

        @Schema(description = "选项列表（select类型）")
        private List<Map<String, Object>> options;

        @Schema(description = "grid布局下占几列")
        private Integer colSpan;

        @Schema(description = "textarea/richtext高度行数")
        private Integer rows;

        @Schema(description = "预设行数据项（table类型，支持字符串或带样式的对象）")
        private List<Object> rowItems;

        @Schema(description = "签核角色（signoff类型）")
        private String signoffRole;

        @Schema(description = "表格元数据（table类型）")
        private FormTableMetaVO table;

        @Schema(description = "三态选择配置（tristate类型）")
        private TristateConfig tristate;

        @Schema(description = "开发经验自定义布局配置（dev_experience类型）")
        private Map<String, Object> devExperience;

        @Schema(description = "最大字符长度限制")
        private Integer maxLength;

        @Schema(description = "是否只读（不可编辑）")
        private Boolean readonly;
    }

    /**
     * 三态选择配置
     */
    @Data
    @Schema(description = "三态选择配置")
    public static class TristateConfig {

        @Schema(description = "是的标签，默认'是'")
        private String yesLabel;

        @Schema(description = "否的标签，默认'否'")
        private String noLabel;

        @Schema(description = "N/A的标签，默认'N/A'")
        private String naLabel;

        @Schema(description = "布局方向：horizontal/vertical")
        private String layout;
    }

    /**
     * 表格元数据视图对象
     */
    @Data
    @Schema(description = "表格元数据视图对象")
    public static class FormTableMetaVO {

        @Schema(description = "行模式：fixed/repeatable")
        private String rowMode;

        @Schema(description = "表头行列表")
        private List<TableHeaderRowVO> headerRows;

        @Schema(description = "列定义")
        private List<TableColumnVO> columns;

        @Schema(description = "默认行数据")
        private List<Map<String, Object>> defaultRows;

        @Schema(description = "横向滚动宽度")
        private Integer scrollX;
    }

    /**
     * 表头行视图对象
     */
    @Data
    @Schema(description = "表头行视图对象")
    public static class TableHeaderRowVO {

        @Schema(description = "单元格列表")
        private List<TableHeaderCellVO> cells;
    }

    /**
     * 表头单元格视图对象
     */
    @Data
    @Schema(description = "表头单元格视图对象")
    public static class TableHeaderCellVO {

        @Schema(description = "标签")
        private String label;

        @Schema(description = "列合并数")
        private Integer colSpan;

        @Schema(description = "行合并数")
        private Integer rowSpan;

        @Schema(description = "列宽度")
        private Integer width;

        @Schema(description = "是否必填")
        private Boolean required;
    }

    /**
     * 表格列视图对象
     */
    @Data
    @Schema(description = "表格列视图对象")
    public static class TableColumnVO {

        @Schema(description = "列key")
        private String key;

        @Schema(description = "列标签")
        private String label;

        @Schema(description = "列类型")
        private String type;

        @Schema(description = "是否必填")
        private Boolean required;

        @Schema(description = "列宽度")
        private Integer width;

        @Schema(description = "选项列表")
        private List<Map<String, Object>> options;
    }

    /**
     * 页脚视图对象
     */
    @Data
    @Schema(description = "页脚视图对象")
    public static class FormFooterVO {

        @Schema(description = "保存年限")
        private Integer retentionYears;

        @Schema(description = "备注")
        private String remark;

        @Schema(description = "是否显示修订日期")
        private Boolean revisionDate;

        @Schema(description = "页脚签核字段列表")
        private List<FooterSignoffVO> signoffFields;
    }

    /**
     * 页脚签核字段视图对象
     */
    @Data
    @Schema(description = "页脚签核字段视图对象")
    public static class FooterSignoffVO {

        @Schema(description = "字段key")
        private String key;

        @Schema(description = "标签，如'编制人'、'默认填表人'")
        private String label;

        @Schema(description = "角色说明")
        private String role;

        @Schema(description = "是否显示日期，默认true")
        private Boolean showDate;
    }
}
