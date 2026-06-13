package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "有害物质列表对象")
public class HazardousSubstanceVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户代码")
    private String customerCode;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "文件UUID")
    private String fileUuid;

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "版本号(V1、V2、V3...)")
    private String version;

    @Schema(description = "更新描述")
    private String description;

    @Schema(description = "更新人姓名")
    private String updaterName;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "是否固定客户(K0000)")
    private Boolean isFixed;
}
