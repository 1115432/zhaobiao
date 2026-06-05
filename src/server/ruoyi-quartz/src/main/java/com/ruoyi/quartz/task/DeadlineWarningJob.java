package com.ruoyi.quartz.task;

import java.text.SimpleDateFormat;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidProjectMilestone;
import com.ruoyi.system.domain.BidUserMessage;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.BidProjectMemberMapper;
import com.ruoyi.system.mapper.BidProjectMilestoneMapper;
import com.ruoyi.system.mapper.BidUserMessageMapper;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 截止预警定时任务
 * 注册到 sys_job 表，每日 08:00 执行
 *   invoke_target  = deadlineWarningJob.executeWarning()
 *   cron_expression= 0 0 8 * * ?
 *
 * 执行逻辑（截止预警）：
 *   1. 从 sys_config 读取预警阈值天数（默认7天）
 *   2. 扫描 bid_project 中状态="进行中"且截止日期在阈值范围内的项目
 *   3. 对每个项目查询所有成员（通过 bid_project_member）
 *   4. 对每个成员检查今日是否已推送过预警（防重推送）
 *   5. 未推送过则写入 bid_user_message（message_type=deadline）
 *
 * 执行逻辑（里程碑预警 - 新增）：
 *   1. 批量更新已逾期里程碑状态为"已逾期"
 *   2. 查询计划日期在7天内且状态为"待完成"的里程碑
 *   3. 对每个里程碑对应项目查询所有成员并推送预警消息
 *
 * @author system
 */
@Component("deadlineWarningJob")
public class DeadlineWarningJob
{
    private static final Logger log = LoggerFactory.getLogger(DeadlineWarningJob.class);

    /** 截止预警阈值配置 Key */
    private static final String DEADLINE_WARN_DAYS_KEY = "workspace.deadline.warn.days";

    /** 预警阈值默认天数 */
    private static final int DEFAULT_WARN_DAYS = 7;

    /** 里程碑预警阈值默认天数 */
    private static final int MILESTONE_WARN_DAYS = 7;

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private BidUserMessageMapper messageMapper;

    @Autowired
    private BidProjectMemberMapper memberMapper;

    @Autowired
    private BidProjectMilestoneMapper milestoneMapper;

    @Autowired
    private ISysConfigService configService;

    /**
     * 截止预警执行入口
     * 由 Quartz 框架通过反射调用，对应 sys_job.invoke_target = deadlineWarningJob.executeWarning()
     * 每日 08:00 触发一次，防重推送保证同一用户同一项目当天只推送一条预警
     *
     * 修改说明：推送范围从仅负责人扩展至项目所有成员
     */
    public void executeWarning()
    {
        log.info("[DeadlineWarningJob] 截止预警任务开始执行");

        // 第一步：读取系统配置中的预警阈值天数
        int warnDays = getWarnDays();
        log.info("[DeadlineWarningJob] 预警阈值：{}天", warnDays);

        // 第二步：查询截止日期在阈值范围内的所有进行中项目
        List<BidProject> warningProjects = projectMapper.selectDeadlineWarningProjects(warnDays);
        if (warningProjects == null || warningProjects.isEmpty())
        {
            log.info("[DeadlineWarningJob] 无需预警的项目，任务结束");
            return;
        }
        log.info("[DeadlineWarningJob] 扫描到 {} 个需预警项目", warningProjects.size());

        // 统计本次推送成功/跳过数量
        int successCount = 0;
        int skipCount    = 0;

        // 第三步：遍历每个项目，向项目所有成员推送截止预警
        for (BidProject project : warningProjects)
        {
            Long projectId = project.getProjectId();

            // 第四步：查询项目所有成员用户ID（扩展：从仅负责人扩展至所有成员）
            List<Long> memberUserIds = memberMapper.selectUserIdsByProjectId(projectId);

            // 如果项目无成员记录，回退到向负责人推送（兼容旧数据）
            if (memberUserIds == null || memberUserIds.isEmpty())
            {
                if (project.getProjectManagerId() != null)
                {
                    memberUserIds = List.of(project.getProjectManagerId());
                }
                else
                {
                    log.warn("[DeadlineWarningJob] 项目[{}]无成员也无负责人，跳过", project.getProjectName());
                    continue;
                }
            }

            // 第五步：对每个成员进行防重推送检查并推送
            for (Long userId : memberUserIds)
            {
                // 防重推送检查，今日是否已推送过该用户+项目的截止预警
                int existCount = messageMapper.countTodayDeadlineWarning(userId, projectId);
                if (existCount > 0)
                {
                    // 今日已推送，跳过，避免重复打扰
                    log.debug("[DeadlineWarningJob] 项目[{}]用户[{}]今日已推送，跳过",
                            project.getProjectName(), userId);
                    skipCount++;
                    continue;
                }

                // 构造截止预警消息并写入 bid_user_message
                BidUserMessage warningMsg = buildDeadlineWarningMessage(project, userId);
                try
                {
                    messageMapper.insertMessage(warningMsg);
                    successCount++;
                    log.info("[DeadlineWarningJob] 项目[{}]已向用户[{}]推送截止预警",
                            project.getProjectName(), userId);
                }
                catch (Exception e)
                {
                    log.error("[DeadlineWarningJob] 项目[{}]推送预警失败：{}",
                            project.getProjectName(), e.getMessage());
                }
            }
        }

        log.info("[DeadlineWarningJob] 截止预警任务完成，推送成功：{}条，跳过（防重）：{}条",
                successCount, skipCount);
    }

    /**
     * 里程碑预警执行入口（新增）
     * 由 Quartz 框架通过反射调用，对应 sys_job.invoke_target = deadlineWarningJob.executeMilestoneWarning()
     * 每日 08:30 触发一次
     *
     * 执行逻辑：
     *   1. 批量更新已逾期里程碑状态为"已逾期"
     *   2. 查询计划日期在7天内且状态为"待完成"的里程碑
     *   3. 对每个里程碑对应项目查询所有成员并推送预警消息
     */
    public void executeMilestoneWarning()
    {
        log.info("[DeadlineWarningJob] 里程碑预警任务开始执行");

        // 第一步：批量更新已逾期里程碑状态（plan_date < CURDATE() 且 status='待完成' → '已逾期'）
        int overdueCount = milestoneMapper.batchUpdateOverdueStatus();
        log.info("[DeadlineWarningJob] 更新已逾期里程碑：{}条", overdueCount);

        // 第二步：查询即将到期的里程碑（7天内，状态为"待完成"）
        List<BidProjectMilestone> upcomingMilestones = milestoneMapper.selectUpcomingMilestones(MILESTONE_WARN_DAYS);
        if (upcomingMilestones == null || upcomingMilestones.isEmpty())
        {
            log.info("[DeadlineWarningJob] 无需预警的里程碑，任务结束");
            return;
        }
        log.info("[DeadlineWarningJob] 扫描到 {} 个需预警里程碑", upcomingMilestones.size());

        // 统计本次推送成功/跳过数量
        int successCount = 0;
        int skipCount    = 0;

        // 第三步：遍历每个里程碑，向对应项目所有成员推送预警
        for (BidProjectMilestone milestone : upcomingMilestones)
        {
            Long projectId = milestone.getProjectId();

            // 查询项目所有成员用户ID
            List<Long> memberUserIds = memberMapper.selectUserIdsByProjectId(projectId);
            if (memberUserIds == null || memberUserIds.isEmpty())
            {
                log.warn("[DeadlineWarningJob] 里程碑对应项目[{}]无成员，跳过", projectId);
                continue;
            }

            // 对每个成员推送里程碑到期预警
            for (Long userId : memberUserIds)
            {
                // 防重推送检查（使用 projectId 作为 sourceId）
                int existCount = messageMapper.countTodayDeadlineWarning(userId, projectId);
                if (existCount > 0)
                {
                    skipCount++;
                    continue;
                }

                // 构造里程碑预警消息
                BidUserMessage warningMsg = buildMilestoneWarningMessage(milestone, userId, projectId);
                try
                {
                    messageMapper.insertMessage(warningMsg);
                    successCount++;
                    log.info("[DeadlineWarningJob] 里程碑[{}]已向用户[{}]推送预警",
                            milestone.getName(), userId);
                }
                catch (Exception e)
                {
                    log.error("[DeadlineWarningJob] 里程碑[{}]推送预警失败：{}",
                            milestone.getName(), e.getMessage());
                }
            }
        }

        log.info("[DeadlineWarningJob] 里程碑预警任务完成，推送成功：{}条，跳过（防重）：{}条",
                successCount, skipCount);
    }

    // ============================================================
    // 私有方法
    // ============================================================

    /**
     * 从 sys_config 读取截止预警阈值天数
     * 读取失败或配置值非数字时返回默认值 DEFAULT_WARN_DAYS
     *
     * @return 预警阈值天数
     */
    private int getWarnDays()
    {
        try
        {
            String configVal = configService.selectConfigByKey(DEADLINE_WARN_DAYS_KEY);
            if (configVal != null && !configVal.trim().isEmpty())
            {
                return Integer.parseInt(configVal.trim());
            }
        }
        catch (NumberFormatException e)
        {
            log.warn("[DeadlineWarningJob] 配置[{}]值格式错误，使用默认值{}天",
                    DEADLINE_WARN_DAYS_KEY, DEFAULT_WARN_DAYS);
        }
        return DEFAULT_WARN_DAYS;
    }

    /**
     * 构造截止预警消息实体
     * 消息类型固定为 deadline，来源类型为 project
     * 标题和正文使用项目名称和截止时间动态生成
     *
     * @param project 需要预警的项目
     * @param userId  目标用户ID（项目成员）
     * @return 构造好的消息实体
     */
    private BidUserMessage buildDeadlineWarningMessage(BidProject project, Long userId)
    {
        BidUserMessage msg = new BidUserMessage();

        // 生成唯一主键
        msg.setMessageId(generateId());
        msg.setUserId(userId);
        msg.setMessageType("deadline");
        msg.setSourceId(project.getProjectId());
        msg.setSourceType("project");
        msg.setSender("系统自动推送");
        msg.setIsRead(0);

        // 消息标题：含项目名称
        msg.setTitle("【截止预警】" + project.getProjectName() + " 截止日期临近");

        // 消息正文：包含项目名称、截止日期、当前进度
        // 使用 HtmlUtils.htmlEscape 对项目名称进行转义，防止 HTML 注入 / 存储型 XSS
        String escapedName = HtmlUtils.htmlEscape(project.getProjectName());
        String deadlineStr = project.getDeadline() != null
                ? new SimpleDateFormat("yyyy-MM-dd").format(project.getDeadline())
                : "未知";
        String progressStr = project.getProgress() != null
                ? project.getProgress() + "%" : "未知";
        msg.setContent("系统检测到您参与的项目 <strong>"
                + escapedName
                + "</strong> 截止日期临近。<br><br>"
                + "<strong>截止日期：</strong>" + deadlineStr + "<br>"
                + "<strong>当前进度：</strong>" + progressStr + "<br><br>"
                + "请及时确认文件准备情况，确保在截止日期前完成提交。");

        return msg;
    }

    /**
     * 构造里程碑预警消息实体（新增）
     * 消息类型固定为 deadline，来源类型为 milestone
     * 标题和正文使用里程碑名称和项目名称动态生成
     *
     * @param milestone 需要预警的里程碑
     * @param userId    目标用户ID
     * @param projectId 项目ID
     * @return 构造好的消息实体
     */
    private BidUserMessage buildMilestoneWarningMessage(BidProjectMilestone milestone, Long userId, Long projectId)
    {
        BidUserMessage msg = new BidUserMessage();

        // 生成唯一主键
        msg.setMessageId(generateId());
        msg.setUserId(userId);
        msg.setMessageType("deadline");
        msg.setSourceId(projectId);
        msg.setSourceType("milestone");
        msg.setSender("系统自动推送");
        msg.setIsRead(0);

        // 消息标题：含里程碑名称和项目名称
        String projectName = milestone.getProjectName() != null ? milestone.getProjectName() : "项目";
        msg.setTitle("【里程碑预警】" + projectName + " - " + milestone.getName() + " 即将到期");

        // 消息正文：包含里程碑名称、项目名称、计划日期
        String escapedMilestoneName = HtmlUtils.htmlEscape(milestone.getName());
        String escapedProjectName = HtmlUtils.htmlEscape(projectName);
        String planDateStr = milestone.getPlanDate() != null
                ? new SimpleDateFormat("yyyy-MM-dd").format(milestone.getPlanDate())
                : "未知";
        msg.setContent("系统检测到您参与的项目 <strong>"
                + escapedProjectName
                + "</strong> 的关键节点 <strong>"
                + escapedMilestoneName
                + "</strong> 即将到期。<br><br>"
                + "<strong>计划日期：</strong>" + planDateStr + "<br><br>"
                + "请及时跟进，确保按时完成。");

        return msg;
    }

    /**
     * 生成唯一 Long 类型主键
     * 时间戳高位 + 随机低位组合，兼容 MySQL bigint 主键
     *
     * @return 唯一 Long ID
     */
    private Long generateId()
    {
        // 相对于 2020-01-01 的秒数左移16位，低16位填随机数
        long epochBase = 1577836800L;
        long timePart  = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart  = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
