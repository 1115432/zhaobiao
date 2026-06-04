package com.ruoyi.web.controller.workspace;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.BidUserMessage;
import com.ruoyi.system.service.IBidMessageService;

/**
 * 业务消息接口 Controller
 * 路由前缀：/message
 * 所有接口均校验消息所有权，防止越权访问他人消息
 *
 * @author system
 */
@RestController
@RequestMapping("/message")
public class MessageController extends BaseController
{
    @Autowired
    private IBidMessageService messageService;

    /**
     * 分页查询当前用户消息列表
     * 支持按消息类型和已读状态过滤
     * GET /message/list?messageType=approval&isRead=0&pageNum=1&pageSize=20
     *
     * @param messageType 消息类型过滤（approval/approval_result/deadline/collab/system），不传查全部
     * @param isRead      已读状态过滤（0未读/1已读），不传查全部
     * @return TableDataInfo 分页结果
     */
    @GetMapping("/list")
    public TableDataInfo getMessageList(
            @RequestParam(value = "messageType", required = false) String messageType,
            @RequestParam(value = "isRead", required = false) Integer isRead)
    {
        Long userId = getUserId();
        // 启动 PageHelper 分页拦截
        startPage();
        List<BidUserMessage> list = messageService.listMessages(userId, messageType, isRead);
        return getDataTable(list);
    }

    /**
     * 标记单条消息已读
     * 内部校验消息所有权：非本人消息返回 403 提示
     * PUT /message/{id}/read
     *
     * @param id 消息ID（路径参数）
     * @return AjaxResult，越权时返回错误信息
     */
    @PutMapping("/{id}/read")
    public AjaxResult markRead(@PathVariable("id") Long id)
    {
        Long userId = getUserId();
        // 先查询消息是否存在及归属，给出精确错误提示
        BidUserMessage msg = messageService.getMessageById(id);
        if (msg == null)
        {
            return error("消息不存在");
        }
        if (!msg.getUserId().equals(userId))
        {
            return error("无权操作他人消息");
        }
        if (msg.getIsRead() != null && msg.getIsRead() == 1)
        {
            return error("消息已读，无需重复操作");
        }
        boolean marked = messageService.markRead(id, userId);
        if (!marked)
        {
            return error("标记已读失败，请稍后重试");
        }
        return success();
    }

    /**
     * 批量标记当前用户消息为已读
     * 可指定消息类型，不传则标记该用户全部未读消息
     * PUT /message/readAll?type=approval
     *
     * @param type 消息类型（可选），不传时标记全部
     * @return AjaxResult，包含影响行数
     */
    @PutMapping("/readAll")
    public AjaxResult markAllRead(
            @RequestParam(value = "type", required = false) String type)
    {
        Long userId = getUserId();
        int rows = messageService.markReadBatch(userId, type);
        return success(rows);
    }

    /**
     * 获取当前用户各消息类型未读数统计
     * 前端 Tab 角标渲染使用
     * GET /message/unread
     *
     * @return AjaxResult，data 为 Map<String,Integer>
     *         key：approval / approval_result / deadline / collab / system
     */
    @GetMapping("/unread")
    public AjaxResult getUnreadCounts()
    {
        Long userId = getUserId();
        Map<String, Integer> counts = messageService.getUnreadCounts(userId);
        return success(counts);
    }
}
