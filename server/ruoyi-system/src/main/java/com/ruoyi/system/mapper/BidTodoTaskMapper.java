package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidTodoTask;
import org.apache.ibatis.annotations.Param;

/**
 * 用户待办任务 数据层
 * 对应表：bid_todo_task
 *
 * @author system
 */
public interface BidTodoTaskMapper
{
    /**
     * 写入一条待办任务
     *
     * @param task 待办任务实体（taskId 由调用方使用雪花算法生成后传入）
     * @return 影响行数
     */
    int insertTask(BidTodoTask task);

    /**
     * 查询用户待办列表
     *
     * @param userId 目标用户ID
     * @param status 状态过滤：0待处理 / 1已完成 / null 查全部
     * @return 待办任务列表，按 due_time 升序排列
     */
    List<BidTodoTask> selectTodoList(@Param("userId") Long userId,
                                     @Param("status") Integer status);

    /**
     * 更新单条待办任务状态
     *
     * @param taskId 任务ID
     * @param status 新状态（0待处理 / 1已完成）
     * @return 影响行数
     */
    int updateStatus(@Param("taskId") Long taskId,
                     @Param("status") Integer status);

    /**
     * 统计当前用户待处理（status=0）待办数
     *
     * @param userId 目标用户ID
     * @return 待处理待办总数
     */
    int countPending(@Param("userId") Long userId);

    /**
     * 按来源业务ID查询待办列表
     * 用于项目详情页展示关联待办
     *
     * @param sourceId 来源业务ID（项目ID）
     * @return 待办列表
     */
    List<BidTodoTask> selectBySourceId(@Param("sourceId") Long sourceId);
}
