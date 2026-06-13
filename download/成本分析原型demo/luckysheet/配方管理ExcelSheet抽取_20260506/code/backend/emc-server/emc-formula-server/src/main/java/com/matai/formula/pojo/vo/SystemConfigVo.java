package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.SystemConfig;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通用配置VO
 *
 * @author Matai
 * @date 2025-09-02
 */
@AutoMapper(target = SystemConfig.class)
@Data
@Schema(description = "通用配置响应对象")
public class SystemConfigVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "配置名称")
    private String name;

    @Schema(description = "配置值（JSON格式）")
    private String json;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "更新人")
    private Long updateBy;
}