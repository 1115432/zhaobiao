package com.ruoyi.quartz.task;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidUserMessage;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.BidUserMessageMapper;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 截止预警定时任务
 * 注册到 sys_job 表，每日 08:00 执行
 *   invoke_target  = deadlineWarningJob.executeWarning()
 *   cron_expression= 0 0 8 * * ?
 *
 * 执行逻辑：
 *   1. 从 sys_config 读取预警阈值天数（默认7天）
 *   2. 扫描 bid_project 中状态="进行中"且截止日期在阈值范围内的项目
 *   3. 对每个项目的负责人检查今日是否已推送过预警（防重推送）
 *   4. 未推送过则写入 bid_user_message（message_type=deadline）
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

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private BidUserMessageMapper messageMapper;

    @Autowired
    private ISysConfigService configService;

    /**
     * 截止预警执行入口
     * 由 Quartz 框架通过反射调用，对应 sys_job.invoke_target = deadlineWarningJob.executeWarning()
     * 每日 08:00 触发一次，防重推送保证同一用户同一项目当天只推送一条预警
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

        // 第三步：遍历每个项目，向项目负责人推送截止预警
        for (BidProject project : warningProjects)
        {
            // 项目必须有负责人
            if (project.getProjectManagerId() == null)
            {
                log.warn("[DeadlineWarningJob] 项目[{}]无负责人，跳过", project.getProjectName());
                continue;
            }

            Long userId    = project.getProjectManagerId();
            Long projectId = project.getProjectId();

            // 第四步：防重推送检查，今日是否已推送过该用户+项目的截止预警
            int existCount = messageMapper.countTodayDeadlineWarning(userId, projectId);
            if (existCount > 0)
            {
                // 今日已推送，跳过，避免重复打扰
                log.debug("[DeadlineWarningJob] 项目[{}]用户[{}]今日已推送，跳过",
                        project.getProjectName(), userId);
                skipCount++;
                continue;
            }

            // 第五步：构造截止预警消息并写入 bid_user_message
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

        log.info("[DeadlineWarningJob] 任务完成，推送成功：{}条，跳过（防重）：{}条",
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
     * @param userId  目标用户ID（项目负责人）
     * @return 构造好的消息实体
     */
    private BidUserMessage buildDeadlineWarningMessage(BidProject project, Long userId)
    {
        BidUserMessage msg = new BidUserMessage();

        // 生成唯一主键：时间戳高位 + 随机低位
        msg.setMessageId(generateId());
        msg.setUserId(userId);
        msg.setMessageType("deadline");
        msg.setSourceId(project.getProjectId());
        msg.setSourceType("project");
        msg.setSender("系统自动推送");
        msg.setIsRead(0);

        // 消息标题：含项目名称，方便用户快速识别（普通文本字段，无需转义）
        msg.setTitle("【截止预警】" + project.getProjectName() + " 截止日期临近");

        // 消息正文：包含项目名称、截止日期、当前进度
        // 使用 HtmlUtils.htmlEscape 对项目名称进行转义，防止 HTML 注入 / 存储型 XSS
        String escapedName = HtmlUtils.htmlEscape(project.getProjectName());
        String deadlineStr = project.getDeadline() != null
                ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(project.getDeadline())
                : "未知";
        String progressStr = project.getProgress() != null
                ? project.getProgress() + "%" : "未知";
        msg.setContent("系统检测到您负责的项目 <strong>"
                + escapedName
                + "</strong> 截止日期临近。<br><br>"
                + "<strong>截止日期：</strong>" + deadlineStr + "<br>"
                + "<strong>当前进度：</strong>" + progressStr + "<br><br>"
                + "请及时确认文件准备情况，确保在截止日期前完成提交。");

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
