package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.Customer;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客户视图对象
 *
 * @author Matai
 * @date 2025-12-19
 */
@Data
@Schema(description = "客户视图对象")
@AutoMapper(target = Customer.class)
public class CustomerVo {

    @Schema(description = "客户ID")
    private Long id;

    @Schema(description = "客户名称")
    private String name;

    @Schema(description = "客户代码")
    private String code;

    @Schema(description = "销售负责人")
    private String salesOwner;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "是否在使用中")
    private Boolean inUse;
}
