package com.matai.formula.pojo.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 工作台聚合数据视图对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class WorkbenchDashboardVo {

    /**
     * 按类型分组的任务列表（all/formula/production/test/apqp）
     */
    private Map<String, List<TaskItemVo>> tasks;

    /**
     * 消息通知列表
     */
    private List<NotificationVo> notifications;

    /**
     * 统计数据
     */
    private StatisticsVo statistics;

    /**
     * 设备状态列表
     */
    private List<DeviceStatusVo> devices;

    /**
     * 最近操作列表
     */
    private List<RecentOperationVo> recentOperations;

    /**
     * 值日信息
     */
    private DutyInfoVo dutyInfo;
}
