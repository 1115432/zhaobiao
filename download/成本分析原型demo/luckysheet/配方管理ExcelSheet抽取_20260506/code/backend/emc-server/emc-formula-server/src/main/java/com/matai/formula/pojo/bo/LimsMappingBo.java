package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data @Schema(description = "数据映射展示对象")
public class LimsMappingBo {
    private String id;
    private String sourceSystem;
    private String targetModule;
    private String externalField;
    private String localField;
    private String dataType;
    private Integer isEnabled;
}
