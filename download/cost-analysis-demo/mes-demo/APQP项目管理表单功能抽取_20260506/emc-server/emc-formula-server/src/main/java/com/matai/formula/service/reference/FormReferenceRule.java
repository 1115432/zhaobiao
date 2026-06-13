package com.matai.formula.service.reference;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FormReferenceRule {

    private String ruleId;

    private String ruleType;

    private String sharedValueKey;

    private SourceRef source;

    private List<TargetRef> targets = new ArrayList<>();

    private TargetRef target;

    private List<SourceRef> sources = new ArrayList<>();

    private String cardinality;

    private String mergePolicy;

    private String fillMode;

    private String syncMode;

    private String sourceRevisionPolicy;

    private Integer priority;

    private MergeOptions mergeOptions;

    private String description;

    @Data
    public static class SourceRef {
        private String sourceType;
        private Long formTplId;
        private String pageKey;
        private String path;
        private String scope;
        private String presetKey;
        private Object value;
        private Object staticValue;
        private String sourceRevisionPolicy;
    }

    @Data
    public static class TargetRef {
        private Long formTplId;
        private String pageKey;
        private String path;
        private String kind;
    }

    @Data
    public static class MergeOptions {
        private String separator;
        private List<String> prefixLabels = new ArrayList<>();
    }
}
