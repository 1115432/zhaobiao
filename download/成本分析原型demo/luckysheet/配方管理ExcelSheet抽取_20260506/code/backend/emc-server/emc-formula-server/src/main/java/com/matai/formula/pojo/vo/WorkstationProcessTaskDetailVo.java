package com.matai.formula.pojo.vo;

import com.matai.formula.enums.WorkstationTypeEnum;
import lombok.Data;

import java.util.List;

/**
 * @author HuYiBao
 * @date 2025/9/29 9:41
 * @description
 */
@Data
public class WorkstationProcessTaskDetailVo {

    @Data
    public static class StartupTaskDetailVo{

        /**
         * 开机顺序ID
         */
        private Long id;

        /**
         * 工作台类型
         */
        private WorkstationTypeEnum workstationType;

        /**
         * 工作台
         */
        private Long workstationId;

        /**
         * 开机顺序
         */
        private Integer order;

        /**
         * 索引
         */
        private Integer index;

        /**
         * 工序任务明细列表
         */
        private List<ProcessTaskVo> processTasks;

    }

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 工作台名称
     */
    private String workstationName;

    /**
     * 工作台类型
     */
    private WorkstationTypeEnum workstationType;

    /**
     * 开机顺序列表
     */
    private List<StartupTaskDetailVo> startupTaskDetails;

}
