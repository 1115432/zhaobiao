package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@Schema(description = "有害物质上传对象")
public class HazardousSubstanceUploadDto {

    @NotEmpty(message = "客户ID列表不能为空")
    @Schema(description = "客户ID列表(字符串类型,避免Long精度丢失)")
    private List<String> customerIds;

    @NotEmpty(message = "文件列表不能为空")
    @Schema(description = "文件列表")
    private List<MultipartFile> files;

    @Size(max = 200, message = "备注不能超过200字")
    @Schema(description = "备注")
    private String description;
}
