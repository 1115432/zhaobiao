package com.ruoyi.web.controller.workspace;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidTodoTask;
import com.ruoyi.system.service.IWorkspaceService;

/**
 * 工作台聚合接口 Controller
 * 路由前缀：/workspace
 * 当前用户数据通过 BaseController.getUserId() 获取，无需前端传入
 *
 * @author system
 */
@RestController
@RequestMapping("/workspace")
public class WorkspaceController extends BaseController
{
    @Autowired
    private IWorkspaceService workspaceService;

    /**
     * 返回工作台统计概览（4个统计卡片数据）
     * 包含：进行中项目数 / 待处理事项数 / 本周截止项目数 / 未读消息数
     * GET /workspace/overview
     *
     * @return AjaxResult，data 为 Map<String, Integer>
     *         key：activeProjects / pendingTodos / weekDeadlines / unreadMessages
     */
    @GetMapping("/overview")
    public AjaxResult getOverview()
    {
        // 从 Token 中解析当前用户ID，不依赖前端传参
        Long userId = getUserId();
        Map<String, Integer> overview = workspaceService.getOverview(userId);
        return success(overview);
    }

    /**
     * 返回当前用户参与的招投标项目列表
     * 支持按项目状态筛选；使用 PageHelper 分页
     * GET /workspace/projects?status=进行中&pageNum=1&pageSize=10
     *
     * @param status 状态筛选（进行中 / 投标准备 / 审批中 / 已中标 / 方案制定），不传返回全部
     * @return TableDataInfo 分页结果
     */
    @GetMapping("/projects")
    public TableDataInfo getProjects(
            @RequestParam(value = "status", required = false) String status)
    {
        Long userId = getUserId();
        // 启动 PageHelper 分页拦截
        startPage();
        List<BidProject> list = workspaceService.getProjectList(userId, status);
        return getDataTable(list);
    }

    /**
     * 返回当前用户待处理待办列表（status=0）
     * 超时任务优先排列
     * GET /workspace/todos
     *
     * @return AjaxResult，data 为 List<BidTodoTask>
     */
    @GetMapping("/todos")
    public AjaxResult getTodos()
    {
        Long userId = getUserId();
        List<BidTodoTask> list = workspaceService.getTodoList(userId);
        return success(list);
    }

    /**
     * 返回截止预警项目列表
     * 预警阈值从 sys_config(workspace.deadline.warn.days) 读取，默认7天
     * 按剩余天数从少到多排序，颜色区分由前端判断（≤5天红色 / ≤14天橙色）
     * GET /workspace/deadline
     *
     * @return AjaxResult，data 为 List<BidProject>
     */
    @GetMapping("/deadline")
    public AjaxResult getDeadlines()
    {
        Long userId = getUserId();
        List<BidProject> list = workspaceService.getDeadlineList(userId);
        return success(list);
    }
}
