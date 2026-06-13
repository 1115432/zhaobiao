package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 生产任务类型VO
 *
 * @author AI Assistant
 * @date 2025/1/22
 * @description 生产任务类型视图对象
 */
@Data
@Schema(description = "生产任务类型视图对象")
public class ProcessTaskTypeVo {

    /**
     * 任务类型代码
     */
    @Schema(description = "任务类型代码")
    private Integer code;

    /**
     * 任务类型名称
     */
    @Schema(description = "任务类型名称")
    private String name;

    /**
     * 构造函数
     */
    public ProcessTaskTypeVo() {
    }

    /**
     * 构造函数
     */
    public ProcessTaskTypeVo(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}