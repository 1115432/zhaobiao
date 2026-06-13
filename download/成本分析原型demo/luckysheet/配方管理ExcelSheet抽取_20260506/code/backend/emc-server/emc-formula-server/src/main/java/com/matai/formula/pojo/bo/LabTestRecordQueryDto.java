package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "测试记录查询DTO")
public class LabTestRecordQueryDto extends BaseQuery {
    @Schema(description = "样品编号") private String sampleCode;
    @Schema(description = "测试项目") private String testProject;
    @Schema(description = "是否合格") private Integer isPass;
}
