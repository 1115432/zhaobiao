package com.matai.formula.pojo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 快捷入口配置请求对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class ShortcutConfigDto {

    /**
     * 快捷入口key列表，最多8个
     */
    @NotNull(message = "快捷入口列表不能为空")
    @Size(max = 8, message = "快捷入口最多配置8个")
    private List<@Size(max = 50, message = "快捷入口key长度不能超过50") String> shortcuts;
}
