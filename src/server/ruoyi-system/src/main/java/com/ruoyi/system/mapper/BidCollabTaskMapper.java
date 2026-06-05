package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidCollabTask;
import org.apache.ibatis.annotations.Param;

/**
 * 协同任务 数据层
 * 对应表：bid_collab_task
 * 提供任务CRUD及按指派人查询
 *
 * @author system
 */
public interface BidCollabTaskMapper
{
    /**
     * 新增协同任务
     *
     * @param task 任务实体
     * @return 影响行数
     */
    int insertTask(BidCollabTask task);

    /**
     * 按文档标识查询任务列表
     *
     * @param docName 文档唯一标识
     * @return 任务列表
     */
    List<BidCollabTask> selectByDocName(@Param("docName") String docName);

    /**
     * 按主键查询任务
     *
     * @param id 任务ID
     * @return 任务实体
     */
    BidCollabTask selectById(@Param("id") Long id);

    /**
     * 更新任务状态
     *
     * @param id 任务ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 按指派人查询待处理任务
     *
     * @param assigneeId 指派人用户ID
     * @return 任务列表
     */
    List<BidCollabTask> selectByAssignee(@Param("assigneeId") Long assigneeId);
}
