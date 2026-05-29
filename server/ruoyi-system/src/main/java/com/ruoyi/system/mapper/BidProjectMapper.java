package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidProject;
import org.apache.ibatis.annotations.Param;

/**
 * 招投标项目 数据层
 * 对应表：bid_project
 * 工作台聚合查询使用，按项目负责人过滤当前用户可见的项目
 *
 * @author system
 */
public interface BidProjectMapper
{
    /**
     * 查询当前用户参与的项目列表
     * 按截止日期升序排列，使紧急项目置顶
     *
     * @param userId 项目负责人用户ID
     * @param status 状态过滤，传 null 时返回全部状态
     * @return 项目列表
     */
    List<BidProject> selectProjectListByUser(@Param("userId") Long userId,
                                              @Param("status") String status);

    /**
     * 统计当前用户进行中的项目数量
     *
     * @param userId 项目负责人用户ID
     * @return 进行中项目数
     */
    int countActiveByUser(@Param("userId") Long userId);

    /**
     * 查询本周内截止的项目数量（用于工作台统计卡片）
     * 本周指：当前时间到 7 天后
     *
     * @param userId 项目负责人用户ID
     * @return 本周截止项目数
     */
    int countDeadlineThisWeekByUser(@Param("userId") Long userId);

    /**
     * 查询截止预警范围内的进行中项目列表
     * 用于 DeadlineWarningJob 和工作台截止预警面板
     * 条件：status='进行中' AND deadline BETWEEN NOW() AND NOW()+#{days}天
     *
     * @param days 预警提前天数（从 sys_config 读取）
     * @return 需要预警的项目列表
     */
    List<BidProject> selectDeadlineWarningProjects(@Param("days") int days);

    /**
     * 查询指定用户的截止预警项目列表，按剩余天数从少到多排序
     * 用于工作台"截止预警面板"展示
     *
     * @param userId 项目负责人用户ID
     * @param days   预警提前天数
     * @return 截止预警项目列表
     */
    List<BidProject> selectDeadlineListByUser(@Param("userId") Long userId,
                                               @Param("days") int days);
}
