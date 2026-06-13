package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 附件绑定数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "附件绑定数据传输对象")
public class AttachmentBindDto {

    @NotBlank(message = "业务类型不能为空")
    @Size(max = 50, message = "业务类型最大长度为50字符")
    @Schema(description = "业务类型（PROJECT/FORM/REVIEW/DELAY）")
    private String bizType;

    @NotNull(message = "业务ID不能为空")
    @Schema(description = "业务ID")
    private Long bizId;

    @NotBlank(message = "文件UUID不能为空")
    @Size(max = 200, message = "文件UUID最大长度为200字符")
    @Schema(description = "文件UUID（由文件服务返回）")
    private String fileUuid;

    @NotBlank(message = "文件名称不能为空")
    @Size(max = 200, message = "文件名称最大长度为200字符")
    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Size(max = 50, message = "文件类型最大长度为50字符")
    @Schema(description = "文件类型")
    private String fileType;
}
