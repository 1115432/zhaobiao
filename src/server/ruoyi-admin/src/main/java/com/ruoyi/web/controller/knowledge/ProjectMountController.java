package com.ruoyi.web.controller.knowledge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.vo.MountVO;
import com.ruoyi.system.service.IProjectMountService;

/**
 * 项目知识库挂载接口
 */
@RestController
@RequestMapping("/project/mount")
public class ProjectMountController extends BaseController
{
    @Autowired
    private IProjectMountService projectMountService;

    @GetMapping("/list")
    public AjaxResult listMounted(@RequestParam("projectId") Long projectId)
    {
        List<MountVO> list = projectMountService.listMounted(projectId);
        return success(list);
    }

    @GetMapping("/available")
    public AjaxResult listAvailable(@RequestParam("projectId") Long projectId)
    {
        List<RagKnowledgeBase> list = projectMountService.listAvailable(projectId, getUserId());
        return success(list);
    }

    @PostMapping
    public AjaxResult mount(@RequestBody Map<String, Long> body)
    {
        Long projectId = body.get("projectId");
        Long kbId = body.get("kbId");
        Long id = projectMountService.mount(projectId, kbId, getUserId());
        Map<String, Object> data = new HashMap<>();
        data.put("id", String.valueOf(id));
        return success(data);
    }

    @DeleteMapping
    public AjaxResult unmount(@RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "projectId", required = false) Long projectId,
            @RequestParam(value = "kbId", required = false) Long kbId,
            @RequestBody(required = false) Map<String, Long> body)
    {
        if (body != null)
        {
            if (body.get("projectId") != null)
            {
                projectId = body.get("projectId");
            }
            if (body.get("kbId") != null)
            {
                kbId = body.get("kbId");
            }
            if (body.get("id") != null)
            {
                id = body.get("id");
            }
        }
        if (projectId != null && kbId != null)
        {
            projectMountService.unmountByProjectAndKb(projectId, kbId);
        }
        else if (id != null)
        {
            projectMountService.unmount(id);
        }
        else
        {
            return error("请指定挂载记录 id 或 projectId + kbId");
        }
        return success();
    }
}
