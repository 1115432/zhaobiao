package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidTodoTask;

/**
 * 工作台聚合服务接口
 * 跨模块汇总当前用户工作台所需数据：项目、待办、消息、截止预警
 * 设计原则：一次接口请求返回完整工作台数据，前端无需多次请求
 *
 * @author system
 */
public interface IWorkspaceService
{
    /**
     * 聚合返回工作台统计概览（4个统计卡片数据）
     * 包含：进行中项目数、待处理待办数、本周截止项目数、未读消息数
     *
     * @param userId 当前登录用户ID
     * @return 统计数据 Map，key：activeProjects / pendingTodos / weekDeadlines / unreadMessages
     */
    Map<String, Integer> getOverview(Long userId);

    /**
     * 查询当前用户参与的招投标项目列表
     * 数据来源：bid_project，按截止日期升序排列
     *
     * @param userId 当前登录用户ID
     * @param status 状态筛选，传 null 时返回全部状态
     * @return 项目列表
     */
    List<BidProject> getProjectList(Long userId, String status);

    /**
     * 查询当前用户待处理待办列表（status=0）
     * 数据来源：bid_todo_task，超时任务优先排列
     *
     * @param userId 当前登录用户ID
     * @return 待处理待办列表
     */
    List<BidTodoTask> getTodoList(Long userId);

    /**
     * 查询当前用户关联项目的截止预警列表
     * 预警阈值从 sys_config(workspace.deadline.warn.days) 读取，默认7天
     * 按剩余天数升序排列
     *
     * @param userId 当前登录用户ID
     * @return 截止预警项目列表
     */
    List<BidProject> getDeadlineList(Long userId);
}
