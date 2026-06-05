package com.ruoyi.system.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidTodoTask;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.BidTodoTaskMapper;
import com.ruoyi.system.mapper.BidUserMessageMapper;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.IWorkspaceService;

/**
 * 工作台聚合服务实现
 * 依赖：BidProjectMapper、BidTodoTaskMapper、BidUserMessageMapper、ISysConfigService
 * 一次接口请求返回完整工作台所需数据，避免前端多次请求
 *
 * @author system
 */
@Service
public class WorkspaceServiceImpl implements IWorkspaceService
{
    /** 截止预警阈值配置 Key，在 sys_config 表中存储 */
    private static final String DEADLINE_WARN_DAYS_KEY = "workspace.deadline.warn.days";

    /** 截止预警默认天数（sys_config 未配置时使用） */
    private static final int DEFAULT_WARN_DAYS = 7;

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private BidTodoTaskMapper todoTaskMapper;

    @Autowired
    private BidUserMessageMapper messageMapper;

    @Autowired
    private ISysConfigService configService;

    /**
     * 聚合返回工作台统计概览（4个卡片数据）
     * 串行执行四个统计查询，按需可改造为异步并行以提升性能
     *
     * @param userId 当前登录用户ID
     * @return key：activeProjects / pendingTodos / weekDeadlines / unreadMessages
     */
    @Override
    public Map<String, Integer> getOverview(Long userId)
    {
        Map<String, Integer> overview = new HashMap<>(4);

        // 统计1：进行中项目数
        int activeProjects = projectMapper.countActiveByUser(userId);
        overview.put("activeProjects", activeProjects);

        // 统计2：待处理待办数（status=0）
        int pendingTodos = todoTaskMapper.countPending(userId);
        overview.put("pendingTodos", pendingTodos);

        // 统计3：本周（7天内）截止项目数
        int weekDeadlines = projectMapper.countDeadlineThisWeekByUser(userId);
        overview.put("weekDeadlines", weekDeadlines);

        // 统计4：未读消息数
        int unreadMessages = messageMapper.selectUnreadCount(userId);
        overview.put("unreadMessages", unreadMessages);

        return overview;
    }

    /**
     * 查询当前用户参与的招投标项目列表
     * 支持按状态筛选，按截止日期升序排列
     *
     * @param userId 当前登录用户ID
     * @param status 状态筛选，null 返回全部
     * @return 项目列表
     */
    @Override
    public List<BidProject> getProjectList(Long userId, String status)
    {
        return projectMapper.selectProjectListByUser(userId, status);
    }

    /**
     * 查询当前用户待处理待办列表（status=0）
     * 超时任务（due_time < NOW）优先排列，前端以红色标注
     *
     * @param userId 当前登录用户ID
     * @return 待处理待办列表
     */
    @Override
    public List<BidTodoTask> getTodoList(Long userId)
    {
        // 只查待处理状态（status=0）
        return todoTaskMapper.selectTodoList(userId, 0);
    }

    /**
     * 查询当前用户截止预警项目列表
     * 预警阈值从 sys_config 读取；读取失败时使用默认值 DEFAULT_WARN_DAYS
     *
     * @param userId 当前登录用户ID
     * @return 截止预警项目列表，按剩余天数升序
     */
    @Override
    public List<BidProject> getDeadlineList(Long userId)
    {
        // 从系统配置读取预警阈值天数
        int warnDays = getWarnDays();
        return projectMapper.selectDeadlineListByUser(userId, warnDays);
    }

    // ============================================================
    // 私有方法
    // ============================================================

    /**
     * 从 sys_config 中读取截止预警阈值天数
     * 配置 Key：workspace.deadline.warn.days
     * 读取失败或未配置时返回默认值 DEFAULT_WARN_DAYS
     *
     * @return 预警阈值天数
     */
    private int getWarnDays()
    {
        try
        {
            String configVal = configService.selectConfigByKey(DEADLINE_WARN_DAYS_KEY);
            if (configVal != null && !configVal.isEmpty())
            {
                return Integer.parseInt(configVal.trim());
            }
        }
        catch (NumberFormatException e)
        {
            // 配置值格式错误，使用默认值
        }
        return DEFAULT_WARN_DAYS;
    }
}
