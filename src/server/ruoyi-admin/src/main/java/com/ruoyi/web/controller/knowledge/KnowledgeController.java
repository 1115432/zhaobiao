package com.ruoyi.web.controller.knowledge;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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
import com.ruoyi.system.domain.BidCompetitor;
import com.ruoyi.system.domain.BidCompetitorBidRecord;
import com.ruoyi.system.domain.BidKnowledgeItem;
import com.ruoyi.system.domain.vo.KnowledgeReferenceRequest;
import com.ruoyi.system.service.IKnowledgeService;

/**
 * 知识库、竞争对手管理接口
 */
@RestController
@RequestMapping("/knowledge")
public class KnowledgeController extends BaseController
{
    @Autowired
    private IKnowledgeService knowledgeService;

    /**
     * 知识条目列表查询
     */
    @GetMapping("/items")
    public AjaxResult listKnowledgeItems(BidKnowledgeItem filter,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate)
    {
        startPage();
        List<BidKnowledgeItem> list = knowledgeService.listKnowledgeItems(filter, keyword, startDate, endDate);
        TableDataInfo table = getDataTable(list);
        Map<String, Object> data = new HashMap<>();
        data.put("list", table.getRows());
        data.put("total", table.getTotal());
        return success(data);
    }

    /**
     * 知识条目详情
     */
    @GetMapping("/items/{id}")
    public AjaxResult getKnowledgeItem(@PathVariable("id") Long id)
    {
        BidKnowledgeItem item = knowledgeService.getKnowledgeItem(id);
        return success(item);
    }

    /**
     * 新增知识条目
     */
    @PostMapping("/items")
    public AjaxResult createKnowledgeItem(@RequestBody BidKnowledgeItem item)
    {
        Long userId = getUserId();
        item.setCreateBy(userId);
        item.setUpdateBy(userId);
        Long id = knowledgeService.createKnowledgeItem(item);
        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        return success(data);
    }

    /**
     * 更新知识条目
     */
    @PutMapping("/items/{id}")
    public AjaxResult updateKnowledgeItem(@PathVariable("id") Long id, @RequestBody BidKnowledgeItem item)
    {
        item.setUpdateBy(getUserId());
        knowledgeService.updateKnowledgeItem(id, item);
        return success();
    }

    /**
     * 删除知识条目
     */
    @DeleteMapping("/items/{id}")
    public AjaxResult deleteKnowledgeItem(@PathVariable("id") Long id)
    {
        knowledgeService.deleteKnowledgeItem(id);
        return success();
    }

    /**
     * 引用知识条目
     */
    @PostMapping("/items/{id}/reference")
    public AjaxResult referenceKnowledgeItem(@PathVariable("id") Long id,
            @RequestBody KnowledgeReferenceRequest request)
    {
        int refCount = knowledgeService.referenceKnowledgeItem(id, request.getProjectId(), request.getReferenceScene());
        Map<String, Object> data = new HashMap<>();
        data.put("refCount", refCount);
        return success(data);
    }

    /**
     * 关键词检索知识条目
     */
    @GetMapping("/search")
    public AjaxResult searchKnowledge(@RequestParam("keyword") String keyword,
            @RequestParam(value = "itemType", required = false) String itemType,
            @RequestParam(value = "limit", defaultValue = "20") int limit)
    {
        List<BidKnowledgeItem> list = knowledgeService.searchKnowledge(keyword, itemType, limit);
        return success(list);
    }

    /**
     * 语义检索（RAG向量检索）
     */
    @GetMapping("/semantic-search")
    public AjaxResult semanticSearch(@RequestParam("keyword") String keyword,
            @RequestParam("projectId") Long projectId,
            @RequestParam(value = "limit", defaultValue = "20") int limit)
    {
        return success(knowledgeService.semanticSearch(keyword, projectId, limit));
    }

    /**
     * 竞争对手列表
     */
    @GetMapping("/competitors")
    public AjaxResult listCompetitors(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "industry", required = false) String industry)
    {
        startPage();
        List<BidCompetitor> list = knowledgeService.listCompetitors(keyword, industry);
        TableDataInfo table = getDataTable(list);
        Map<String, Object> data = new HashMap<>();
        data.put("list", table.getRows());
        data.put("total", table.getTotal());
        return success(data);
    }

    /**
     * 竞争对手详情
     */
    @GetMapping("/competitors/{id}")
    public AjaxResult getCompetitor(@PathVariable("id") Long id)
    {
        BidCompetitor competitor = knowledgeService.getCompetitor(id);
        return success(competitor);
    }

    /**
     * 新增竞争对手
     */
    @PostMapping("/competitors")
    public AjaxResult createCompetitor(@RequestBody BidCompetitor competitor)
    {
        Long userId = getUserId();
        competitor.setCreateBy(userId);
        competitor.setUpdateBy(userId);
        Long id = knowledgeService.createCompetitor(competitor);
        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        return success(data);
    }

    /**
     * 更新竞争对手
     */
    @PutMapping("/competitors/{id}")
    public AjaxResult updateCompetitor(@PathVariable("id") Long id, @RequestBody BidCompetitor competitor)
    {
        competitor.setUpdateBy(getUserId());
        knowledgeService.updateCompetitor(id, competitor);
        return success();
    }

    /**
     * 删除竞争对手
     */
    @DeleteMapping("/competitors/{id}")
    public AjaxResult deleteCompetitor(@PathVariable("id") Long id)
    {
        knowledgeService.deleteCompetitor(id);
        return success();
    }

    /**
     * 新增竞争对手投标记录
     */
    @PostMapping("/competitors/{id}/bid-records")
    public AjaxResult createCompetitorRecord(@PathVariable("id") Long competitorId,
            @RequestBody BidCompetitorBidRecord record)
    {
        Long recordId = knowledgeService.createCompetitorRecord(competitorId, record);
        Map<String, Object> data = new HashMap<>();
        data.put("id", recordId);
        return success(data);
    }

    /**
     * 查询竞争对手投标记录
     */
    @GetMapping("/competitors/{id}/bid-records")
    public AjaxResult listCompetitorRecords(@PathVariable("id") Long competitorId)
    {
        List<BidCompetitorBidRecord> list = knowledgeService.listCompetitorRecords(competitorId);
        return success(list);
    }
}
