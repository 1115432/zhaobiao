package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 附件关联列表视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "附件关联列表视图对象")
public class AttachmentListVo {

    @Schema(description = "附件关联ID")
    private Long id;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "文件UUID")
    private String fileUuid;

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "上传人ID")
    private Long uploaderId;

    @Schema(description = "上传人姓名")
    private String uploaderName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
