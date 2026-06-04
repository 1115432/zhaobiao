package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidProjectMilestone;
import org.apache.ibatis.annotations.Param;

/**
 * 项目里程碑 数据层
 * 对应表：bid_project_milestone
 * 承载项目关键节点，支持新增/标记完成/逾期自动标注
 *
 * @author system
 */
public interface BidProjectMilestoneMapper
{
    /**
     * 新增里程碑
     * 写入 bid_project_milestone 全部字段，id 由调用方生成
     * 默认状态为"待完成"
     *
     * @param milestone 里程碑实体
     * @return 影响行数
     */
    int insertMilestone(BidProjectMilestone milestone);

    /**
     * 更新里程碑
     * 用于标记完成（status=已完成, completeTime=当前时间）等操作
     *
     * @param milestone 里程碑实体（id 必填）
     * @return 影响行数
     */
    int updateMilestone(BidProjectMilestone milestone);

    /**
     * 查询项目里程碑列表
     * 按计划日期升序排列
     *
     * @param projectId 项目ID
     * @return 里程碑列表
     */
    List<BidProjectMilestone> selectMilestonesByProjectId(@Param("projectId") Long projectId);

    /**
     * 查询即将到期里程碑
     * 用于 DeadlineWarningJob 里程碑预警
     * 条件：plan_date 在当前到 days 天内 AND status='待完成'
     *
     * @param days 预警提前天数
     * @return 即将到期的里程碑列表（含 projectName 扩展字段）
     */
    List<BidProjectMilestone> selectUpcomingMilestones(@Param("days") int days);

    /**
     * 批量更新已逾期里程碑状态
     * 将 plan_date < CURDATE() 且 status='待完成' 的里程碑标记为"已逾期"
     * 由 DeadlineWarningJob 每日执行
     *
     * @return 更新行数
     */
    int batchUpdateOverdueStatus();
}
