package com.ruoyi.web.controller.project;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidProjectMember;
import com.ruoyi.system.domain.BidProjectMilestone;
import com.ruoyi.system.domain.BidProjectStatusLog;
import com.ruoyi.system.domain.BidTodoTask;
import com.ruoyi.system.domain.vo.AddMemberRequest;
import com.ruoyi.system.domain.vo.ChangeStatusRequest;
import com.ruoyi.system.domain.vo.UpdateMemberRoleRequest;
import com.ruoyi.system.service.IBidProjectService;

/**
 * 项目管理接口 Controller
 * 路由前缀：/project
 * 所有接口需校验当前用户对项目的数据权限
 * 当前用户ID通过 BaseController.getUserId() 获取，无需前端传入
 *
 * @author system
 */
@RestController
@RequestMapping("/project")
public class BidProjectController extends BaseController
{
    @Autowired
    private IBidProjectService projectService;


    // ============================================================
    // 项目看板接口
    // ============================================================

    /**
     * 看板统计卡片 + 预警信息
     * GET /project/board/stats
     * 返回各状态项目数量统计 + 即将到期/已逾期里程碑数量
     *
     * @return AjaxResult，data 为 Map<String, Object>
     */
    @GetMapping("/board/stats")
    public AjaxResult getBoardStats()
    {
        Map<String, Object> stats = projectService.getBoardStats();
        return success(stats);
    }

    /**
     * 看板视图数据
     * GET /project/board/kanban
     * 按状态分组返回项目卡片列表
     *
     * @return AjaxResult，data 为 Map<String, List<BidProject>>
     */
    @GetMapping("/board/kanban")
    public AjaxResult getBoardKanban()
    {
        Map<String, List<BidProject>> kanbanData = projectService.getBoardKanban();
        return success(kanbanData);
    }

    /**
     * 列表视图数据（分页）
     * GET /project/board/list?status=进行中&pageNum=1&pageSize=10
     *
     * @param status 状态筛选，不传返回全部
     * @return TableDataInfo 分页结果
     */
    @GetMapping("/board/list")
    public TableDataInfo getBoardList(
            @RequestParam(value = "status", required = false) String status)
    {
        // 启动 PageHelper 分页拦截
        startPage();
        List<BidProject> list = projectService.getBoardList(status);
        return getDataTable(list);
    }

    /**
     * 时间轴视图数据
     * GET /project/board/timeline
     * 返回项目时间跨度数据，用于 ECharts 甘特图展示
     *
     * @return AjaxResult，data 为 List<BidProject>
     */
    @GetMapping("/board/timeline")
    public AjaxResult getBoardTimeline()
    {
        List<BidProject> list = projectService.getBoardTimeline();
        return success(list);
    }

    // ============================================================
    // 我的项目接口
    // ============================================================

    /**
     * 我的项目列表（筛选+分页）
     * GET /project/mine/list?status=进行中&projectName=xxx&managerName=xxx&pageNum=1&pageSize=10
     *
     * @param status      状态筛选
     * @param projectName 项目名称模糊查询
     * @param managerName 负责人名称模糊查询
     * @return TableDataInfo 分页结果
     */
    @GetMapping("/mine/list")
    public TableDataInfo getMineList(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "projectName", required = false) String projectName,
            @RequestParam(value = "managerName", required = false) String managerName)
    {
        Long userId = getUserId();
        // 启动 PageHelper 分页拦截
        startPage();
        List<BidProject> list = projectService.getMineList(userId, status, projectName, managerName);
        return getDataTable(list);
    }

    // ============================================================
    // 项目详情与CRUD接口
    // ============================================================

    /**
     * 项目详情
     * GET /project/{id}
     *
     * @param id 项目主键
     * @return AjaxResult，data 为 BidProject
     */
    @GetMapping("/{id}")
    public AjaxResult getProjectDetail(@PathVariable("id") Long id)
    {
        BidProject project = projectService.getProjectDetail(id, getUserId());
        return success(project);
    }

    /**
     * 新建项目
     * POST /project
     * 核心业务：自动生成编号、设置状态、添加创建人为项目经理、创建里程碑、写入状态记录
     *
     * @param project 项目实体
     * @return AjaxResult，data 为新建项目ID
     */
    @PostMapping
    public AjaxResult createProject(@RequestBody BidProject project)
    {
        // 自动设置项目负责人为当前用户
        project.setProjectManagerId(getUserId());
        Long projectId = projectService.createProject(project);
        return success(projectId);
    }

    /**
     * 编辑项目
     * PUT /project/{id}
     *
     * @param id      项目主键
     * @param project 项目实体（仅含需更新的字段）
     * @return AjaxResult
     */
    @PutMapping("/{id}")
    public AjaxResult updateProject(@PathVariable("id") Long id,
                                     @RequestBody BidProject project)
    {
        projectService.updateProject(id, project, getUserId());
        return success();
    }

    /**
     * 变更项目状态
     * PUT /project/{id}/status
     * 请求体包含 toStatus 和 reason
     *
     * @param id     项目主键
     * @param params 请求参数（toStatus, reason）
     * @return AjaxResult
     */
    @PutMapping("/{id}/status")
    public AjaxResult changeProjectStatus(@PathVariable("id") Long id,
                                           @RequestBody ChangeStatusRequest request)
    {
        Long operatorId = getUserId();
        projectService.changeProjectStatus(id, request.getToStatus(), request.getReason(), operatorId);
        return success();
    }

    // ============================================================
    // 成员管理接口
    // ============================================================

    /**
     * 成员列表
     * GET /project/{id}/members
     *
     * @param id 项目主键
     * @return AjaxResult，data 为 List<BidProjectMember>
     */
    @GetMapping("/{id}/members")
    public AjaxResult getProjectMembers(@PathVariable("id") Long id)
    {
        List<BidProjectMember> members = projectService.getProjectMembers(id, getUserId());
        return success(members);
    }

    /**
     * 添加成员
     * POST /project/{id}/members
     * 请求体包含 userId 和 role
     *
     * @param id     项目主键
     * @param params 请求参数（userId, role）
     * @return AjaxResult
     */
    @PostMapping("/{id}/members")
    public AjaxResult addProjectMember(@PathVariable("id") Long id,
                                        @RequestBody AddMemberRequest request)
    {
        projectService.addProjectMember(id, request.getUserId(), request.getRole(), getUserId());
        return success();
    }

    /**
     * 移除成员
     * DELETE /project/{id}/members/{userId}
     *
     * @param id     项目主键
     * @param userId 用户ID
     * @return AjaxResult
     */
    @DeleteMapping("/{id}/members/{userId}")
    public AjaxResult removeProjectMember(@PathVariable("id") Long id,
                                           @PathVariable("userId") Long userId)
    {
        projectService.removeProjectMember(id, userId, getUserId());
        return success();
    }

    /**
     * 调整角色
     * PUT /project/{id}/members/{userId}/role
     * 请求体包含 role
     *
     * @param id     项目主键
     * @param userId 用户ID
     * @param params 请求参数（role）
     * @return AjaxResult
     */
    @PutMapping("/{id}/members/{userId}/role")
    public AjaxResult updateMemberRole(@PathVariable("id") Long id,
                                        @PathVariable("userId") Long userId,
                                        @RequestBody UpdateMemberRoleRequest request)
    {
        projectService.updateMemberRole(id, userId, request.getRole(), getUserId());
        return success();
    }

    // ============================================================
    // 里程碑管理接口
    // ============================================================

    /**
     * 里程碑列表
     * GET /project/{id}/milestones
     *
     * @param id 项目主键
     * @return AjaxResult，data 为 List<BidProjectMilestone>
     */
    @GetMapping("/{id}/milestones")
    public AjaxResult getProjectMilestones(@PathVariable("id") Long id)
    {
        List<BidProjectMilestone> milestones = projectService.getProjectMilestones(id, getUserId());
        return success(milestones);
    }

    /**
     * 新增里程碑
     * POST /project/{id}/milestones
     *
     * @param id        项目主键
     * @param milestone 里程碑实体
     * @return AjaxResult
     */
    @PostMapping("/{id}/milestones")
    public AjaxResult addMilestone(@PathVariable("id") Long id,
                                    @RequestBody BidProjectMilestone milestone)
    {
        projectService.addMilestone(id, milestone, getUserId());
        return success();
    }

    /**
     * 更新里程碑
     * PUT /project/{id}/milestones/{milestoneId}
     *
     * @param id          项目主键
     * @param milestoneId 里程碑ID
     * @param milestone   里程碑实体
     * @return AjaxResult
     */
    @PutMapping("/{id}/milestones/{milestoneId}")
    public AjaxResult updateMilestone(@PathVariable("id") Long id,
                                       @PathVariable("milestoneId") Long milestoneId,
                                       @RequestBody BidProjectMilestone milestone)
    {
        projectService.updateMilestone(id, milestoneId, milestone, getUserId());
        return success();
    }

    // ============================================================
    // 待办和生命周期接口
    // ============================================================

    /**
     * 项目待办
     * GET /project/{id}/todos
     *
     * @param id 项目主键
     * @return AjaxResult，data 为 List<BidTodoTask>
     */
    @GetMapping("/{id}/todos")
    public AjaxResult getProjectTodos(@PathVariable("id") Long id)
    {
        List<BidTodoTask> todos = projectService.getProjectTodos(id, getUserId());
        return success(todos);
    }

    /**
     * 更新待办状态
     * PUT /project/todos/{taskId}
     * 请求体包含 status（0待处理 / 1已完成）
     *
     * @param taskId  待办ID
     * @param params  请求参数（status）
     * @return AjaxResult
     */
    @PutMapping("/todos/{taskId}")
    public AjaxResult updateTodoStatus(@PathVariable("taskId") Long taskId,
                                        @RequestBody Map<String, Integer> params)
    {
        Integer status = params.get("status");
        if (status == null || (status != 0 && status != 1))
        {
            return error("状态参数无效，必须为0或1");
        }
        projectService.updateTodoStatus(taskId, status, getUserId());
        return success();
    }

    /**
     * 新增项目待办
     * POST /project/{id}/todos
     * 请求体包含 title, taskType, dueTime
     *
     * @param id     项目主键
     * @param task   待办实体
     * @return AjaxResult
     */
    @PostMapping("/{id}/todos")
    public AjaxResult createProjectTodo(@PathVariable("id") Long id,
                                         @RequestBody BidTodoTask task)
    {
        projectService.createProjectTodo(id, task, getUserId());
        return success();
    }

    /**
     * 生命周期记录
     * GET /project/{id}/lifecycle
     *
     * @param id 项目主键
     * @return AjaxResult，data 为 List<BidProjectStatusLog>
     */
    @GetMapping("/{id}/lifecycle")
    public AjaxResult getProjectLifecycle(@PathVariable("id") Long id)
    {
        List<BidProjectStatusLog> lifecycle = projectService.getProjectLifecycle(id, getUserId());
        return success(lifecycle);
    }
}
