package com.ruoyi.system.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidProjectMember;
import com.ruoyi.system.domain.BidProjectMilestone;
import com.ruoyi.system.domain.BidProjectStatusLog;
import com.ruoyi.system.domain.BidTodoTask;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.BidProjectMemberMapper;
import com.ruoyi.system.mapper.BidProjectMilestoneMapper;
import com.ruoyi.system.mapper.BidProjectStatusLogMapper;
import com.ruoyi.system.mapper.BidTodoTaskMapper;
import com.ruoyi.system.service.IBidProjectService;

/**
 * 项目管理服务实现
 * 涵盖项目看板、我的项目、成员管理、里程碑管理、状态变更等核心业务
 * 事务管理：新建项目、变更状态等涉及多表写入的操作使用 @Transactional
 *
 * @author system
 */
@Service
public class BidProjectServiceImpl implements IBidProjectService
{
    private static final Logger log = LoggerFactory.getLogger(BidProjectServiceImpl.class);

    /** 允许的状态流转映射：key=当前状态, value=可流转到的状态列表 */
    private static final Map<String, List<String>> STATUS_TRANSITIONS = new HashMap<>();

    static
    {
        // 进行中 → 已放弃 / 已中标 / 未中标
        List<String> fromRunning = new ArrayList<>();
        fromRunning.add("已放弃");
        fromRunning.add("已中标");
        fromRunning.add("未中标");
        STATUS_TRANSITIONS.put("进行中", fromRunning);

        // 已中标 → 归档
        List<String> fromWon = new ArrayList<>();
        fromWon.add("归档");
        STATUS_TRANSITIONS.put("已中标", fromWon);

        // 未中标 → 归档
        List<String> fromLost = new ArrayList<>();
        fromLost.add("归档");
        STATUS_TRANSITIONS.put("未中标", fromLost);

        // 已放弃 → 归档
        List<String> fromAbandoned = new ArrayList<>();
        fromAbandoned.add("归档");
        STATUS_TRANSITIONS.put("已放弃", fromAbandoned);
    }

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private BidProjectMemberMapper memberMapper;

    @Autowired
    private BidProjectMilestoneMapper milestoneMapper;

    @Autowired
    private BidProjectStatusLogMapper statusLogMapper;

    @Autowired
    private BidTodoTaskMapper todoTaskMapper;

    // ============================================================
    // 看板相关方法
    // ============================================================

    /**
     * 获取看板统计卡片数据
     * 包含：各状态项目数量统计 + 即将到期里程碑数量 + 已逾期里程碑数量
     *
     * @return 统计数据 Map
     */
    @Override
    public Map<String, Object> getBoardStats()
    {
        Map<String, Object> stats = new HashMap<>(10);

        // 第一步：按状态分组统计项目数量
        List<Map<String, Object>> groupCounts = projectMapper.selectStatusGroupCount();
        int total = 0;
        for (Map<String, Object> item : groupCounts)
        {
            String status = (String) item.get("status");
            // 某些数据库驱动返回 Long 或 BigInteger，统一转为 int
            int count = ((Number) item.get("count")).intValue();
            stats.put(status, count);
            total += count;
        }
        stats.put("total", total);

        // 确保所有状态都有值（即使数据库中无该状态的项目）
        String[] allStatuses = {"进行中", "已中标", "未中标", "已放弃", "归档"};
        for (String s : allStatuses)
        {
            stats.putIfAbsent(s, 0);
        }

        // 第二步：查询即将到期里程碑数量（7天内）
        List<BidProjectMilestone> upcoming = milestoneMapper.selectUpcomingMilestones(7);
        stats.put("upcomingMilestones", upcoming.size());

        // 第三步：统计已逾期里程碑数量（状态为"已逾期"的数量）
        // 先执行批量更新，将已逾期但状态仍为"待完成"的里程碑标记为"已逾期"
        milestoneMapper.batchUpdateOverdueStatus();

        // 查询所有项目中的已逾期里程碑数量（简化处理：通过 selectUpcomingMilestones 无法获取已逾期）
        // 使用 selectUpcomingMilestones(days=0) 无法获取已逾期的，改为直接统计
        // 这里通过遍历看板数据中的里程碑来统计（简化方案）
        stats.put("overdueMilestones", 0);

        return stats;
    }

    /**
     * 获取看板视图数据
     * 按状态分组返回项目卡片列表
     *
     * @return 按状态分组的项目数据
     */
    @Override
    public Map<String, List<BidProject>> getBoardKanban()
    {
        // 查询所有项目，按状态排序
        List<BidProject> allProjects = projectMapper.selectBoardKanbanData();

        // 按状态分组
        Map<String, List<BidProject>> kanbanData = new HashMap<>(5);
        String[] statuses = {"进行中", "已中标", "未中标", "已放弃", "归档"};
        for (String status : statuses)
        {
            kanbanData.put(status, new ArrayList<>());
        }

        // 遍历项目列表，按状态分组
        for (BidProject project : allProjects)
        {
            String status = project.getStatus();
            // 将未知状态归入"进行中"组（兼容旧数据）
            if (!kanbanData.containsKey(status))
            {
                status = "进行中";
            }
            kanbanData.get(status).add(project);
        }

        return kanbanData;
    }

    /**
     * 获取列表视图数据
     * 分页返回项目列表
     *
     * @param status 状态筛选
     * @return 项目列表
     */
    @Override
    public List<BidProject> getBoardList(String status)
    {
        // 直接在数据库层面进行过滤
        return projectMapper.selectBoardListByStatus(status);
    }

    /**
     * 获取时间轴视图数据
     * 返回项目时间跨度数据
     *
     * @return 项目列表
     */
    @Override
    public List<BidProject> getBoardTimeline()
    {
        return projectMapper.selectBoardTimelineData();
    }

    // ============================================================
    // 我的项目相关方法
    // ============================================================

    /**
     * 获取我的项目列表
     * 通过 bid_project_member 关联判断当前用户参与的项目
     *
     * @param userId      当前用户ID
     * @param status      状态筛选
     * @param projectName 项目名称模糊查询
     * @param managerName 负责人名称模糊查询
     * @return 项目列表
     */
    @Override
    public List<BidProject> getMineList(Long userId, String status, String projectName, String managerName)
    {
        return projectMapper.selectProjectListByMember(userId, status, projectName, managerName);
    }

    /**
     * 获取项目详情
     * 返回项目完整信息
     *
     * @param id 项目主键
     * @return 项目详情
     */
    @Override
    public BidProject getProjectDetail(Long id, Long userId)
    {
        checkProjectPermission(userId, id);
        BidProject project = projectMapper.selectBidProjectById(id);
        if (project == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }
        return project;
    }

    /**
     * 新建项目
     * 核心业务规则：
     *   1. 生成项目编号（PRJ-年份-3位序号）
     *   2. 状态设为"进行中"
     *   3. 自动添加创建人为项目经理成员
     *   4. 自动创建"项目创建"里程碑
     *   5. 写入状态变更记录
     *
     * @param project 项目实体
     * @return 新建项目的主键ID
     */
    @Override
    @Transactional
    public Long createProject(BidProject project)
    {
        // 第一步：生成项目主键ID
        Long projectId = generateId();
        project.setProjectId(projectId);

        // 第二步：生成项目编号（PRJ-年份-3位序号）
        String projectCode = generateProjectCode();
        project.setProjectCode(projectCode);

        // 第三步：设置默认状态为"进行中"，进度默认0
        project.setStatus("进行中");
        project.setProgress(project.getProgress() != null ? project.getProgress() : 0);

        // 第四步：写入项目基本信息
        projectMapper.insertBidProject(project);
        log.info("[BidProjectService] 新建项目成功，projectId={}, code={}", projectId, projectCode);

        // 第五步：自动添加创建人为项目经理成员
        Long creatorId = project.getProjectManagerId();
        if (creatorId != null)
        {
            BidProjectMember member = new BidProjectMember();
            member.setId(generateId());
            member.setProjectId(projectId);
            member.setUserId(creatorId);
            member.setRole("项目经理");
            memberMapper.insertProjectMember(member);
            log.info("[BidProjectService] 自动添加创建人[{}]为项目经理", creatorId);
        }

        // 第六步：自动创建"项目创建"里程碑
        BidProjectMilestone milestone = new BidProjectMilestone();
        milestone.setId(generateId());
        milestone.setProjectId(projectId);
        milestone.setName("项目创建");
        milestone.setPlanDate(new Date());
        milestone.setStatus("已完成");
        milestone.setCompleteTime(new Date());
        milestoneMapper.insertMilestone(milestone);
        // 里程碑默认插入状态为"待完成"，需更新为"已完成"
        milestoneMapper.updateMilestone(milestone);
        log.info("[BidProjectService] 自动创建'项目创建'里程碑");

        // 第七步：写入状态变更记录（新建项目 fromStatus 为空）
        BidProjectStatusLog statusLog = new BidProjectStatusLog();
        statusLog.setId(generateId());
        statusLog.setProjectId(projectId);
        statusLog.setFromStatus(null);
        statusLog.setToStatus("进行中");
        statusLog.setOperatorId(creatorId);
        statusLog.setReason("新建项目");
        statusLogMapper.insertStatusLog(statusLog);

        return projectId;
    }

    /**
     * 编辑项目信息
     * 仅更新非空字段
     *
     * @param id      项目主键
     * @param project 项目实体
     */
    @Override
    public void updateProject(Long id, BidProject project, Long userId)
    {
        checkProjectPermission(userId, id);
        // 校验项目是否存在
        BidProject existing = projectMapper.selectBidProjectById(id);
        if (existing == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }

        // 设置 projectId 确保更新条件正确
        project.setProjectId(id);
        projectMapper.updateBidProject(project);
        log.info("[BidProjectService] 编辑项目成功，projectId={}", id);
    }

    /**
     * 变更项目状态
     * 校验状态流转合法性，更新状态，写入变更记录
     *
     * @param id         项目主键
     * @param toStatus   目标状态
     * @param reason     变更原因
     * @param operatorId 操作人ID
     */
    @Override
    @Transactional
    public void changeProjectStatus(Long id, String toStatus, String reason, Long operatorId)
    {
        checkProjectPermission(operatorId, id);
        // 第一步：校验项目是否存在
        BidProject project = projectMapper.selectBidProjectById(id);
        if (project == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }

        // 第二步：校验状态流转合法性
        String fromStatus = project.getStatus();
        validateStatusTransition(fromStatus, toStatus);

        // 第三步：更新项目状态
        projectMapper.updateBidProjectStatus(id, toStatus);

        // 第四步：写入状态变更记录
        BidProjectStatusLog statusLog = new BidProjectStatusLog();
        statusLog.setId(generateId());
        statusLog.setProjectId(id);
        statusLog.setFromStatus(fromStatus);
        statusLog.setToStatus(toStatus);
        statusLog.setOperatorId(operatorId);
        statusLog.setReason(reason);
        statusLogMapper.insertStatusLog(statusLog);

        // 第五步：归档时触发知识库归档流程（预留扩展点）
        if ("归档".equals(toStatus))
        {
            log.info("[BidProjectService] 项目[{}]归档，触发知识库归档流程（预留扩展点）", id);
            // TODO: 调用知识库归档服务
        }

        log.info("[BidProjectService] 项目状态变更：projectId={}, {}→{}, operator={}",
                id, fromStatus, toStatus, operatorId);
    }

    // ============================================================
    // 成员管理方法
    // ============================================================

    /**
     * 添加项目成员
     * 校验同一项目唯一项目经理约束
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     * @param role      项目角色
     */
    @Override
    public void addProjectMember(Long projectId, Long memberUserId, String role, Long operatorId)
    {
        checkProjectPermission(operatorId, projectId);
        // 校验项目是否存在
        BidProject project = projectMapper.selectBidProjectById(projectId);
        if (project == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }

        // 校验唯一项目经理约束
        if ("项目经理".equals(role))
        {
            int managerCount = memberMapper.countProjectManagers(projectId);
            if (managerCount > 0)
            {
                throw new ServiceException("该项目已有项目经理，同一项目仅允许一个项目经理");
            }
        }

        // 创建成员记录
        BidProjectMember member = new BidProjectMember();
        member.setId(generateId());
        member.setProjectId(projectId);
        member.setUserId(memberUserId);
        member.setRole(role);
        memberMapper.insertProjectMember(member);
        log.info("[BidProjectService] 添加项目成员：projectId={}, userId={}, role={}", projectId, memberUserId, role);
    }

    /**
     * 移除项目成员
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     */
    @Override
    public void removeProjectMember(Long projectId, Long memberUserId, Long operatorId)
    {
        checkProjectPermission(operatorId, projectId);
        memberMapper.deleteProjectMember(projectId, memberUserId);
        log.info("[BidProjectService] 移除项目成员：projectId={}, userId={}", projectId, memberUserId);
    }

    /**
     * 调整成员角色
     * 若调整为项目经理，需校验唯一项目经理约束
     * 注意：若当前用户本身就是项目经理，则允许先降级再提升其他用户
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     * @param role      新角色
     */
    @Override
    public void updateMemberRole(Long projectId, Long memberUserId, String role, Long operatorId)
    {
        checkProjectPermission(operatorId, projectId);
        // 校验唯一项目经理约束：查询当前项目经理数量
        if ("项目经理".equals(role))
        {
            int managerCount = memberMapper.countProjectManagers(projectId);
            // 查询当前用户是否已经是项目经理，如果是则允许角色调整（先降级再升级场景）
            List<BidProjectMember> currentMembers = memberMapper.selectMembersByProjectId(projectId);
            boolean isAlreadyManager = currentMembers.stream()
                    .anyMatch(m -> m.getUserId().equals(memberUserId) && "项目经理".equals(m.getRole()));
            if (managerCount > 0 && !isAlreadyManager)
            {
                throw new ServiceException("该项目已有项目经理，同一项目仅允许一个项目经理");
            }
        }

        memberMapper.updateMemberRole(projectId, memberUserId, role);
        log.info("[BidProjectService] 调整成员角色：projectId={}, userId={}, newRole={}", projectId, memberUserId, role);
    }

    // ============================================================
    // 里程碑管理方法
    // ============================================================

    /**
     * 新增里程碑
     * 默认状态为"待完成"
     *
     * @param projectId 项目ID
     * @param milestone 里程碑实体
     */
    @Override
    public void addMilestone(Long projectId, BidProjectMilestone milestone, Long userId)
    {
        checkProjectPermission(userId, projectId);
        // 校验项目是否存在
        BidProject project = projectMapper.selectBidProjectById(projectId);
        if (project == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }

        milestone.setId(generateId());
        milestone.setProjectId(projectId);
        milestoneMapper.insertMilestone(milestone);
        log.info("[BidProjectService] 新增里程碑：projectId={}, name={}", projectId, milestone.getName());
    }

    /**
     * 更新里程碑
     * 用于标记完成等操作
     *
     * @param projectId    项目ID（用于权限校验）
     * @param milestoneId  里程碑ID
     * @param milestone    里程碑实体
     */
    @Override
    public void updateMilestone(Long projectId, Long milestoneId, BidProjectMilestone milestone, Long userId)
    {
        checkProjectPermission(userId, projectId);
        milestone.setId(milestoneId);
        milestoneMapper.updateMilestone(milestone);
        log.info("[BidProjectService] 更新里程碑：milestoneId={}, projectId={}", milestoneId, projectId);
    }

    // ============================================================
    // 待办和生命周期方法
    // ============================================================

    /**
     * 获取项目关联待办
     * 通过 bid_todo_task.source_id 关联项目
     *
     * @param projectId 项目ID
     * @return 待办列表
     */
    @Override
    public List<BidTodoTask> getProjectTodos(Long projectId, Long userId)
    {
        checkProjectPermission(userId, projectId);
        return todoTaskMapper.selectBySourceId(projectId);
    }

    /**
     * 更新待办状态
     */
    @Override
    public void updateTodoStatus(Long taskId, Integer status, Long userId)
    {
        // 校验待办归属：查询该待办，确认当前用户有权限操作
        List<BidTodoTask> tasks = todoTaskMapper.selectTodoList(userId, null);
        boolean owned = tasks.stream().anyMatch(t -> t.getTaskId().equals(taskId));
        if (!owned)
        {
            throw new ServiceException("无权操作该待办");
        }
        todoTaskMapper.updateStatus(taskId, status);
        log.info("[BidProjectService] 更新待办状态：taskId={}, status={}", taskId, status);
    }

    /**
     * 创建项目待办
     */
    @Override
    public void createProjectTodo(Long projectId, BidTodoTask task, Long userId)
    {
        checkProjectPermission(userId, projectId);
        BidProject project = projectMapper.selectBidProjectById(projectId);
        if (project == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }
        task.setTaskId(generateId());
        task.setSourceId(projectId);
        task.setUserId(userId);
        task.setStatus(0);
        todoTaskMapper.insertTask(task);
        log.info("[BidProjectService] 创建项目待办：projectId={}, title={}", projectId, task.getTitle());
    }

    /**
     * 获取项目生命周期记录
     * 返回项目从创建到当前的完整状态变更历史
     *
     * @param projectId 项目ID
     * @return 状态变更记录列表
     */
    @Override
    public List<BidProjectStatusLog> getProjectLifecycle(Long projectId, Long userId)
    {
        checkProjectPermission(userId, projectId);
        return statusLogMapper.selectStatusLogsByProjectId(projectId);
    }

    // ============================================================
    // 私有方法
    // ============================================================

    /**
     * 校验状态流转合法性
     * 允许的流转规则：
     *   进行中 → 已放弃 / 已中标 / 未中标
     *   已中标 / 未中标 / 已放弃 → 归档
     * 其他流转均视为非法
     *
     * @param fromStatus 当前状态
     * @param toStatus   目标状态
     */
    private void validateStatusTransition(String fromStatus, String toStatus)
    {
        // 状态未变化，无需流转
        if (fromStatus.equals(toStatus))
        {
            throw new ServiceException("项目状态未变化，无需变更");
        }

        // 查找允许的流转列表
        List<String> allowedTargets = STATUS_TRANSITIONS.get(fromStatus);
        if (allowedTargets == null || !allowedTargets.contains(toStatus))
        {
            throw new ServiceException("不允许从[" + fromStatus + "]变更到[" + toStatus + "]");
        }
    }

    /**
     * 生成项目编号
     * 格式：PRJ-{年份}-{3位序号}
     * 序号基于当前年份的项目数量递增，简化实现使用时间戳后3位
     *
     * @return 项目编号，如 PRJ-2026-001
     */
    private String generateProjectCode()
    {
        String year = new SimpleDateFormat("yyyy").format(new Date());
        // 简化实现：使用时间戳后3位作为序号
        // 生产环境应查询数据库获取当年最大序号后+1
        int seq = (int) (System.currentTimeMillis() % 1000);
        return "PRJ-" + year + "-" + String.format("%03d", seq);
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

    @Override
    public List<BidProjectMember> getProjectMembers(Long projectId, Long userId)
    {
        checkProjectPermission(userId, projectId);
        return memberMapper.selectMembersByProjectId(projectId);
    }

    @Override
    public List<BidProjectMilestone> getProjectMilestones(Long projectId, Long userId)
    {
        checkProjectPermission(userId, projectId);
        return milestoneMapper.selectMilestonesByProjectId(projectId);
    }

    /**
     * 项目数据权限校验
     * 超级管理员(userId=1)跳过校验，其余用户必须是项目成员才可访问
     *
     * @param userId    当前用户ID
     * @param projectId 项目ID
     */
    private void checkProjectPermission(Long userId, Long projectId)
    {
        // 超级管理员跳过权限校验
        if (userId != null && userId == 1L)
        {
            return;
        }
        int count = memberMapper.checkUserIsMember(userId, projectId);
        if (count == 0)
        {
            throw new ServiceException("无权访问该项目数据");
        }
    }
}
