package com.matai.formula.pojo.dto;

import com.matai.formula.pojo.entity.Customer;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 客户数据传输对象
 *
 * @author Matai
 * @date 2025-12-19
 */
@Data
@Schema(description = "客户数据传输对象")
@AutoMapper(target = Customer.class)
public class CustomerDto {

    @Schema(description = "客户ID（编辑时必填）")
    private Long id;

    @NotBlank(message = "客户名称不能为空")
    @Size(max = 100, message = "客户名称最大长度为100字符")
    @Schema(description = "客户名称")
    private String name;

    @NotBlank(message = "客户代码不能为空")
    @Size(max = 50, message = "客户代码最大长度为50字符")
    @Schema(description = "客户代码")
    private String code;

    @NotBlank(message = "销售负责人不能为空")
    @Size(max = 50, message = "销售负责人最大长度为50字符")
    @Schema(description = "销售负责人")
    private String salesOwner;
}
