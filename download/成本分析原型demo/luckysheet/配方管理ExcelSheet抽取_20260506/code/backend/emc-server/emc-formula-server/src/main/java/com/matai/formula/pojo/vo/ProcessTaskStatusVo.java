package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 生产任务状态VO
 *
 * @author AI Assistant
 * @date 2025/10/27
 * @description 生产任务状态视图对象
 */
@Data
@Schema(description = "生产任务状态视图对象")
public class ProcessTaskStatusVo {

    /**
     * 状态代码
     */
    @Schema(description = "状态代码")
    private Integer code;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String name;

    /**
     * 构造函数
     */
    public ProcessTaskStatusVo() {
    }

    /**
     * 构造函数
     */
    public ProcessTaskStatusVo(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
