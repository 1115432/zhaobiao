package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "有害物质列表对象")
public class HazardousSubstanceListVo {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "文件UUID")
    private String fileUuid;

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "更新人")
    private String updaterName;

    @Schema(description = "更新描述")
    private String description;
}
