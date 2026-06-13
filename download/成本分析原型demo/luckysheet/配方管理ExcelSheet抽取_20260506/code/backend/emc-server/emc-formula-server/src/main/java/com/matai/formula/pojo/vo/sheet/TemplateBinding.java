package com.matai.formula.pojo.vo.sheet;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 模板绑定定义
 */
@Data
public class TemplateBinding {

    private String pageKey;

    private List<BindingRule> bindings = new ArrayList<>();

    @Data
    public static class BindingRule {
        private String field;
        private String type;
        private String target;
        private String format;
        private List<String> columns = new ArrayList<>();
        private Integer maxRows;
    }
}
