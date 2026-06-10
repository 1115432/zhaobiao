package com.ruoyi.web.controller.knowledge;

import java.util.HashMap;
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
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.RagKnowledgeFile;
import com.ruoyi.system.domain.dto.RagKbCreateRequest;
import com.ruoyi.system.domain.dto.RagMcpSearchRequest;
import com.ruoyi.system.domain.vo.RagCapacityVO;
import com.ruoyi.system.domain.vo.RagMcpSearchResponse;
import com.ruoyi.system.domain.vo.SearchResultVO;
import com.ruoyi.system.service.IRagKnowledgeService;
import com.ruoyi.system.service.IVectorTaskService;

/**
 * RAG知识库管理接口
 */
@RestController
@RequestMapping("/rag")
public class RagKnowledgeController extends BaseController
{
    @Autowired
    private IRagKnowledgeService ragKnowledgeService;

    @Autowired
    private IVectorTaskService vectorTaskService;

    @GetMapping("/knowledge-base")
    public AjaxResult listKnowledgeBase(@RequestParam(value = "attr", required = false) String attr)
    {
        List<RagKnowledgeBase> list = ragKnowledgeService.listKnowledgeBases(getUserId(), attr);
        return success(list);
    }

    @GetMapping("/knowledge-base/{id}")
    public AjaxResult getKnowledgeBase(@PathVariable("id") Long id)
    {
        return success(ragKnowledgeService.getKnowledgeBase(id));
    }

    @PostMapping("/knowledge-base")
    public AjaxResult createKnowledgeBase(@RequestBody RagKbCreateRequest request)
    {
        Long id = ragKnowledgeService.createKnowledgeBase(request, getUserId());
        Map<String, Object> data = new HashMap<>();
        data.put("id", String.valueOf(id));
        return success(data);
    }

    @PutMapping("/knowledge-base")
    public AjaxResult updateKnowledgeBase(@RequestBody RagKbCreateRequest request)
    {
        if (request.getId() == null)
        {
            return error("知识库ID不能为空");
        }
        ragKnowledgeService.updateKnowledgeBase(request.getId(), request, getUserId());
        return success();
    }

    @DeleteMapping("/knowledge-base/{id}")
    public AjaxResult deleteKnowledgeBase(@PathVariable("id") Long id)
    {
        ragKnowledgeService.deleteKnowledgeBase(id, getUserId());
        return success();
    }

    @GetMapping("/capacity")
    public AjaxResult getCapacity()
    {
        RagCapacityVO capacity = ragKnowledgeService.getCapacity(getUserId());
        return success(capacity);
    }

    @PostMapping("/files/upload")
    public AjaxResult uploadFile(@RequestParam("kbId") Long kbId,
            @RequestParam("file") MultipartFile file)
    {
        RagKnowledgeFile result = vectorTaskService.uploadFile(kbId, file, getUserId());
        return success(result);
    }

    @GetMapping("/files")
    public AjaxResult listFiles(@RequestParam("kbId") Long kbId)
    {
        List<RagKnowledgeFile> list = vectorTaskService.listFiles(kbId);
        return success(list);
    }

    @DeleteMapping("/files/{fileId}")
    public AjaxResult deleteFile(@PathVariable("fileId") Long fileId)
    {
        vectorTaskService.deleteFile(fileId, getUserId());
        return success();
    }

    @PostMapping("/files/{fileId}/reparse")
    public AjaxResult reparseFile(@PathVariable("fileId") Long fileId)
    {
        vectorTaskService.reparseFile(fileId, getUserId());
        return success();
    }

    @GetMapping("/search")
    public AjaxResult search(@RequestParam(value = "kbId", required = false) Long kbId,
            @RequestParam(value = "projectId", required = false) Long projectId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "topK", defaultValue = "5") int topK,
            @RequestParam(value = "threshold", required = false) Double threshold)
    {
        String searchText = keyword != null && !keyword.isEmpty() ? keyword : query;
        if (searchText == null || searchText.trim().isEmpty())
        {
            return error("检索关键词不能为空");
        }
        List<SearchResultVO> results;
        if (projectId != null)
        {
            results = ragKnowledgeService.searchByProjectMount(projectId, searchText, topK);
        }
        else if (kbId != null)
        {
            results = ragKnowledgeService.search(kbId, searchText, topK, threshold);
        }
        else
        {
            return error("请指定 kbId 或 projectId");
        }
        return success(results);
    }

    @PostMapping("/kb/mcp/search")
    public AjaxResult mcpSearch(@RequestBody RagMcpSearchRequest request)
    {
        RagMcpSearchResponse data = ragKnowledgeService.mcpSearch(request, null);
        return success(data);
    }
}
