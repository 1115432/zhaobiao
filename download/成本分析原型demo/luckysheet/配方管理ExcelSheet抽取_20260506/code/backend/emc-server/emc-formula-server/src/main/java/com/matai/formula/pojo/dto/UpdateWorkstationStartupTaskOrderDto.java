package com.matai.formula.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UpdateWorkstationStartupTaskOrderDto {

    @Data
    public static class TaskOrderItemDto{
        /**
         * 生产任务ID
         */
        @NotNull(message = "生产任务ID不能为空")
        private Long taskId;

        /**
         * 开机顺序ID
         */
        @NotNull(message = "开机顺序ID不能为空")
        private Long startupId;

        /**
         * 生产任务新的顺序
         */
        @NotNull(message = "生产任务新的顺序不能为空")
        @Min(value = 1, message = "生产任务顺序最小为1")
        private Integer order;
    }

    /**
     * 生产任务列表
     */
    @NotEmpty(message = "生产任务列表不能为空")
    private List<TaskOrderItemDto> taskOrderItems;

}
