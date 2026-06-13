package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;

@Data
@Schema(description = "测试记录业务对象")
public class LabTestRecordBo {
    @Schema(description = "记录ID") private String id;
    @Schema(description = "样品ID") private Long sampleId;
    @Schema(description = "样品编号") private String sampleCode;
    @Schema(description = "配方名称") private String formulaName;
    @Schema(description = "测试轮次") private Integer testRound;
    @Schema(description = "测试项目") private String testProject;
    @Schema(description = "标准值") private String standardValue;
    @Schema(description = "实测值") private String actualValue;
    @Schema(description = "单位") private String unit;
    @Schema(description = "是否合格") private Integer isPass;
    @Schema(description = "测试人名称") private String testerName;
    @Schema(description = "创建时间") private Date createTime;
}
