package com.ruoyi.web.controller.collaboration;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.BidCollabComment;
import com.ruoyi.system.domain.BidCollabDocument;
import com.ruoyi.system.domain.BidCollabTask;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.service.ICollabEditService;

/**
 * 协同编辑接口 Controller
 * 路由前缀：/collaboration
 * 提供文档管理、批注管理、任务管理、在线成员查询接口
 *
 * @author system
 */
@RestController
@RequestMapping("/collaboration")
public class CollabEditController extends BaseController
{
    @Autowired
    private ICollabEditService collabEditService;

    /** 获取项目列表（用于协同编辑项目选择，从bid_project表查询） */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:list')")
    @GetMapping("/project/list")
    public AjaxResult listProjects()
    {
        List<BidProject> list = collabEditService.listProjects();
        return success(list);
    }

    /** 获取项目下文件列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:list')")
    @GetMapping("/file/list/{projectId}")
    public AjaxResult listFiles(@PathVariable Long projectId)
    {
        List<BidCollabDocument> list = collabEditService.listDocuments(projectId);
        return success(list);
    }

    /** 获取在线成员列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:list')")
    @GetMapping("/member/online/{docName}")
    public AjaxResult listOnlineMembers(@PathVariable String docName)
    {
        List<String> members = collabEditService.listOnlineMembers(docName);
        return success(members);
    }

    /** 获取评论批注列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:list')")
    @GetMapping("/comment/list/{docName}")
    public AjaxResult listComments(@PathVariable String docName)
    {
        List<BidCollabComment> list = collabEditService.listComments(docName);
        return success(list);
    }

    /** 提交评论批注 */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:add')")
    @PostMapping("/comment")
    public AjaxResult addComment(@RequestBody BidCollabComment comment)
    {
        comment.setUserId(getUserId());
        comment.setUserName(getUsername());
        Long id = collabEditService.addComment(comment);
        return success(id);
    }

    /** 标记评论为已解决 */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:edit')")
    @PutMapping("/comment/resolve/{id}")
    public AjaxResult resolveComment(@PathVariable Long id)
    {
        boolean result = collabEditService.resolveComment(id);
        return result ? success() : error("标记失败");
    }

    /** 获取协同任务列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:list')")
    @GetMapping("/task/list/{docName}")
    public AjaxResult listTasks(@PathVariable String docName)
    {
        List<BidCollabTask> list = collabEditService.listTasks(docName);
        return success(list);
    }

    /** 创建协同任务 */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:add')")
    @PostMapping("/task")
    public AjaxResult addTask(@RequestBody BidCollabTask task)
    {
        task.setCreatorId(getUserId());
        Long id = collabEditService.addTask(task);
        return success(id);
    }

    /** 保存文档（触发版本快照） */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:edit')")
    @PostMapping("/document/save")
    public AjaxResult saveDocument(@RequestBody BidCollabDocument document)
    {
        // 当snapshotData为null时提供默认空字节数组，避免NOT NULL约束违反
        byte[] defaultSnapshot = new byte[0];
        BidCollabDocument result = collabEditService.saveDocument(
                document.getDocName(), document.getContentText(), defaultSnapshot,
                getUserId(), getUsername());
        return success(result);
    }

    /** 获取文档最新内容（从版本记录中获取最新版本的contentText） */
    @PreAuthorize("@ss.hasPermi('collaboration:edit:list')")
    @GetMapping("/document/content/{docName}")
    public AjaxResult getDocumentContent(@PathVariable String docName)
    {
        String content = collabEditService.getLatestContent(docName);
        return AjaxResult.success("操作成功", content);
    }
}
