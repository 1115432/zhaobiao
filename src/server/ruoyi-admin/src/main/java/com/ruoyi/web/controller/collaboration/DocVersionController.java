package com.ruoyi.web.controller.collaboration;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.BidDocVersion;
import com.ruoyi.system.service.IDocVersionService;

/**
 * 版本管理接口 Controller
 * 路由前缀：/collaboration/version
 * 提供版本历史、版本详情、差异对比、版本回滚、版本标签接口
 *
 * @author system
 */
@RestController
@RequestMapping("/collaboration/version")
public class DocVersionController extends BaseController
{
    @Autowired
    private IDocVersionService docVersionService;

    /** 获取版本历史列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:version:list')")
    @GetMapping("/list/{docName}")
    public AjaxResult listVersions(@PathVariable String docName)
    {
        List<BidDocVersion> list = docVersionService.listVersions(docName);
        return success(list);
    }

    /** 获取版本详情 */
    @PreAuthorize("@ss.hasPermi('collaboration:version:list')")
    @GetMapping("/{id}")
    public AjaxResult getVersion(@PathVariable Long id)
    {
        BidDocVersion version = docVersionService.getVersion(id);
        return success(version);
    }

    /** 版本差异对比 */
    @PreAuthorize("@ss.hasPermi('collaboration:version:list')")
    @GetMapping("/compare")
    public AjaxResult compareVersions(@RequestParam Long versionId1, @RequestParam Long versionId2)
    {
        Map<String, Object> diff = docVersionService.compareVersions(versionId1, versionId2);
        return success(diff);
    }

    /** 回滚至指定版本 */
    @PreAuthorize("@ss.hasPermi('collaboration:version:rollback')")
    @PostMapping("/rollback")
    public AjaxResult rollbackVersion(@RequestBody Map<String, Object> params)
    {
        String docName = (String) params.get("docName");
        Long versionId = Long.valueOf(params.getOrDefault("versionId", "0").toString());
        BidDocVersion result = docVersionService.rollbackVersion(
                docName, versionId, getUserId(), getUsername());
        return success(result);
    }

    /** 添加版本标签 */
    @PreAuthorize("@ss.hasPermi('collaboration:version:edit')")
    @PostMapping("/label")
    public AjaxResult addVersionLabel(@RequestBody Map<String, Object> params)
    {
        Long id = Long.valueOf(params.getOrDefault("id", "0").toString());
        String versionLabel = (String) params.get("versionLabel");
        String remark = (String) params.get("remark");
        boolean result = docVersionService.addVersionLabel(id, versionLabel, remark);
        return result ? success() : error("添加标签失败");
    }
}
