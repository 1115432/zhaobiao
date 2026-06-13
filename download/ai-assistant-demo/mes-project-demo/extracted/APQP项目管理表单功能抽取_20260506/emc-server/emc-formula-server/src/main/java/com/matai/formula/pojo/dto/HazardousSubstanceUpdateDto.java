package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "有害物质更新对象")
public class HazardousSubstanceUpdateDto {

    @NotNull(message = "文件不能为空")
    @Schema(description = "文件")
    private MultipartFile file;

    @Size(max = 200, message = "备注不能超过200字")
    @Schema(description = "备注")
    private String description;
}
