package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidProjectMember;
import com.ruoyi.system.domain.BidProjectMilestone;
import com.ruoyi.system.domain.BidProjectStatusLog;
import com.ruoyi.system.domain.BidTodoTask;

/**
 * 项目管理服务接口
 * 涵盖项目看板、我的项目、成员管理、里程碑管理、状态变更等核心业务
 * 与 IWorkspaceService 职责分离：本接口专注项目CRUD和业务逻辑，IWorkspaceService 专注聚合查询
 *
 * @author system
 */
public interface IBidProjectService
{
    /**
     * 获取看板统计卡片数据
     * 包含：各状态项目数量统计 + 即将到期里程碑数量 + 已逾期里程碑数量
     *
     * @return 统计数据 Map，key 含：total/进行中/已中标/未中标/已放弃/归档/upcomingMilestones/overdueMilestones
     */
    Map<String, Object> getBoardStats();

    /**
     * 获取看板视图数据
     * 按状态分组返回项目卡片列表，用于看板视图按列展示
     *
     * @return 按状态分组的项目数据，key=status, value=项目列表
     */
    Map<String, List<BidProject>> getBoardKanban();

    /**
     * 获取列表视图数据
     * 分页返回项目列表，支持按状态筛选
     *
     * @param status 状态筛选，传 null 时返回全部
     * @return 项目列表
     */
    List<BidProject> getBoardList(String status);

    /**
     * 获取时间轴视图数据
     * 返回项目时间跨度数据，用于 ECharts 甘特图展示
     *
     * @return 项目列表（含创建时间和截止时间）
     */
    List<BidProject> getBoardTimeline();

    /**
     * 获取我的项目列表
     * 通过 bid_project_member 关联判断当前用户参与的项目
     * 支持按状态、项目名称、负责人名称筛选
     *
     * @param userId      当前用户ID
     * @param status      状态筛选，传 null 时返回全部
     * @param projectName 项目名称模糊查询，传 null 时不过滤
     * @param managerName 负责人名称模糊查询，传 null 时不过滤
     * @return 项目列表
     */
    List<BidProject> getMineList(Long userId, String status, String projectName, String managerName);

    /**
     * 获取项目详情
     * 返回项目完整信息，含扩展字段
     *
     * @param id 项目主键
     * @return 项目详情
     */
    BidProject getProjectDetail(Long id, Long userId);

    /**
     * 新建项目
     * 核心业务规则：
     *   1. 生成项目编号（PRJ-年份-3位序号）
     *   2. 状态设为"进行中"
     *   3. 自动添加创建人为项目经理成员
     *   4. 自动创建"项目创建"里程碑
     *   5. 写入状态变更记录
     *
     * @param project 项目实体（projectId 由本方法生成）
     * @return 新建项目的主键ID
     */
    Long createProject(BidProject project);

    /**
     * 编辑项目信息
     * 仅更新非空字段，不更新 projectId 和 createTime
     *
     * @param id      项目主键
     * @param project 项目实体（仅含需更新的字段）
     */
    void updateProject(Long id, BidProject project, Long userId);

    /**
     * 变更项目状态
     * 核心业务规则：
     *   1. 校验状态流转合法性（进行中→已放弃/已中标/未中标；已中标/未中标/已放弃→归档）
     *   2. 更新项目状态
     *   3. 写入状态变更记录（含变更人、变更时间、变更原因）
     *   4. 归档时触发知识库归档流程（预留扩展点）
     *
     * @param id         项目主键
     * @param toStatus   目标状态
     * @param reason     变更原因
     * @param operatorId 操作人ID
     */
    void changeProjectStatus(Long id, String toStatus, String reason, Long operatorId);

    /**
     * 添加项目成员
     * 校验同一项目唯一项目经理约束
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     * @param role      项目角色（项目经理/投标专员/技术顾问/财务）
     */
    void addProjectMember(Long projectId, Long memberUserId, String role, Long operatorId);

    /**
     * 移除项目成员
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     */
    void removeProjectMember(Long projectId, Long memberUserId, Long operatorId);

    /**
     * 调整成员角色
     * 若调整为项目经理，需校验唯一项目经理约束
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     * @param role      新角色
     */
    void updateMemberRole(Long projectId, Long memberUserId, String role, Long operatorId);

    /**
     * 获取项目成员列表
     *
     * @param projectId 项目ID
     * @return 成员列表
     */
    List<BidProjectMember> getProjectMembers(Long projectId, Long userId);

    /**
     * 新增里程碑
     * 默认状态为"待完成"
     *
     * @param projectId 项目ID
     * @param milestone 里程碑实体（id 由本方法生成）
     */
    void addMilestone(Long projectId, BidProjectMilestone milestone, Long userId);

    /**
     * 更新里程碑
     * 用于标记完成（status=已完成, completeTime=当前时间）等操作
     *
     * @param projectId    项目ID（用于权限校验）
     * @param milestoneId  里程碑ID
     * @param milestone    里程碑实体（仅含需更新的字段）
     */
    void updateMilestone(Long projectId, Long milestoneId, BidProjectMilestone milestone, Long userId);

    /**
     * 获取项目里程碑列表
     *
     * @param projectId 项目ID
     * @return 里程碑列表
     */
    List<BidProjectMilestone> getProjectMilestones(Long projectId, Long userId);

    /**
     * 获取项目关联待办
     * 通过 bid_todo_task.source_id 关联项目
     *
     * @param projectId 项目ID
     * @return 待办列表
     */
    List<BidTodoTask> getProjectTodos(Long projectId, Long userId);

    /**
     * 更新待办状态
     *
     * @param taskId  待办ID
     * @param status  新状态（0待处理 / 1已完成）
     * @param userId  当前用户ID（权限校验）
     */
    void updateTodoStatus(Long taskId, Integer status, Long userId);

    /**
     * 创建项目待办
     *
     * @param projectId 项目ID
     * @param task      待办实体
     * @param userId    当前用户ID
     */
    void createProjectTodo(Long projectId, BidTodoTask task, Long userId);

    /**
     * 获取项目生命周期记录
     * 返回项目从创建到当前的完整状态变更历史
     *
     * @param projectId 项目ID
     * @return 状态变更记录列表
     */
    List<BidProjectStatusLog> getProjectLifecycle(Long projectId, Long userId);
}
