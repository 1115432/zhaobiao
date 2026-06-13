package com.matai.formula.pojo.dto;

import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 显示字段设置
 *
 * @author Matai
 * @date 2025-08-13
 */
@AutoMapper(target = SettingJson.class)
@Data
@Schema(description = "显示字段设置")
public class TitleSettingDto {

    @Schema(description = "显示字段列表")
    @NotNull(message = "显示字段不能为空")
    private List<String> titles;
}