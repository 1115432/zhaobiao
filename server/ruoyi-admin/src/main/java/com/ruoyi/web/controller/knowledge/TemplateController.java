package com.ruoyi.web.controller.knowledge;

import java.util.Date;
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
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.BidTemplate;
import com.ruoyi.system.domain.BidTemplateCategory;
import com.ruoyi.system.domain.vo.TemplateReferenceRequest;
import com.ruoyi.system.domain.vo.TemplateStatusRequest;
import com.ruoyi.system.service.ITemplateService;

/**
 * 模板库管理接口
 */
@RestController
@RequestMapping("/knowledge/template")
public class TemplateController extends BaseController
{
    @Autowired
    private ITemplateService templateService;

    /**
     * 模板列表
     */
    @GetMapping("/list")
    public AjaxResult listTemplates(BidTemplate filter,
            @RequestParam(value = "keyword", required = false) String keyword)
    {
        startPage();
        List<BidTemplate> list = templateService.listTemplates(filter, keyword);
        TableDataInfo table = getDataTable(list);
        Map<String, Object> data = new HashMap<>();
        data.put("list", table.getRows());
        data.put("total", table.getTotal());
        return success(data);
    }

    /**
     * 模板详情
     */
    @GetMapping("/{id}")
    public AjaxResult getTemplate(@PathVariable("id") Long id)
    {
        BidTemplate template = templateService.getTemplate(id);
        return success(template);
    }

    /**
     * 新增模板
     */
    @PostMapping
    public AjaxResult createTemplate(@RequestBody BidTemplate template)
    {
        Long userId = getUserId();
        template.setCreateBy(userId);
        template.setUpdateBy(userId);
        if (template.getCreateTime() == null)
        {
            template.setCreateTime(new Date());
        }
        template.setUpdateTime(new Date());
        Long id = templateService.createTemplate(template);
        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        return success(data);
    }

    /**
     * 更新模板
     */
    @PutMapping("/{id}")
    public AjaxResult updateTemplate(@PathVariable("id") Long id, @RequestBody BidTemplate template)
    {
        template.setUpdateBy(getUserId());
        template.setUpdateTime(new Date());
        templateService.updateTemplate(id, template);
        return success();
    }

    /**
     * 切换模板状态
     */
    @PutMapping("/{id}/status")
    public AjaxResult changeTemplateStatus(@PathVariable("id") Long id,
            @RequestBody TemplateStatusRequest request)
    {
        templateService.changeTemplateStatus(id, request.getStatus(), getUserId());
        Map<String, Object> data = new HashMap<>();
        data.put("status", request.getStatus());
        data.put("reason", request.getReason());
        return success(data);
    }

    /**
     * 模板引用
     */
    @PostMapping("/{id}/reference")
    public AjaxResult referenceTemplate(@PathVariable("id") Long id,
            @RequestBody TemplateReferenceRequest request)
    {
        Long operatorId = getUserId();
        Long copyId = templateService.referenceTemplate(id, request.getProjectId(), request.getCopyName(), operatorId);
        BidTemplate template = templateService.getTemplate(id);
        Map<String, Object> data = new HashMap<>();
        data.put("id", copyId);
        data.put("refCount", template.getRefCount());
        data.put("fileUrl", template.getFileUrl());
        return success(data);
    }

    /**
     * 模板分类列表
     */
    @GetMapping("/categories")
    public AjaxResult listCategories(@RequestParam(value = "keyword", required = false) String keyword)
    {
        startPage();
        List<BidTemplateCategory> list = templateService.listCategories(keyword);
        TableDataInfo table = getDataTable(list);
        Map<String, Object> data = new HashMap<>();
        data.put("list", table.getRows());
        data.put("total", table.getTotal());
        return success(data);
    }

    /**
     * 新增模板分类
     */
    @PostMapping("/categories")
    public AjaxResult createCategory(@RequestBody BidTemplateCategory category)
    {
        Long userId = getUserId();
        category.setCreateBy(userId);
        category.setUpdateBy(userId);
        category.setCreateTime(new Date());
        category.setUpdateTime(new Date());
        Long id = templateService.createCategory(category);
        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        return success(data);
    }

    /**
     * 更新模板分类
     */
    @PutMapping("/categories/{id}")
    public AjaxResult updateCategory(@PathVariable("id") Long id, @RequestBody BidTemplateCategory category)
    {
        category.setUpdateBy(getUserId());
        category.setUpdateTime(new Date());
        templateService.updateCategory(id, category);
        return success();
    }

    /**
     * 删除模板分类
     */
    @DeleteMapping("/categories/{id}")
    public AjaxResult deleteCategory(@PathVariable("id") Long id)
    {
        templateService.deleteCategory(id);
        return success();
    }
}
