package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "有害物质履历对象")
public class HazardousSubstanceHistoryVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "版本号(V1、V2、V3...)")
    private String version;

    @Schema(description = "状态(current当前版本 / history历史版本)")
    private String status;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "更新人姓名")
    private String updaterName;

    @Schema(description = "更新描述")
    private String description;

    @Schema(description = "文件大小(从文件服务获取)")
    private Long fileSize;

    @Schema(description = "文件UUID(用于下载)")
    private String fileUuid;
}
