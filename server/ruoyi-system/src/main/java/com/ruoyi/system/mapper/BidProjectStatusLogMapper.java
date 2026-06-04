package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidProjectStatusLog;
import org.apache.ibatis.annotations.Param;

/**
 * 项目状态变更记录 数据层
 * 对应表：bid_project_status_log
 * 记录项目从创建到归档的完整状态变化历史
 *
 * @author system
 */
public interface BidProjectStatusLogMapper
{
    /**
     * 写入状态变更记录
     * id 由调用方生成，createTime 默认当前时间
     *
     * @param log 状态变更记录实体
     * @return 影响行数
     */
    int insertStatusLog(BidProjectStatusLog log);

    /**
     * 查询项目状态变更历史
     * 按变更时间升序排列，展示项目从创建到当前的完整生命周期
     * 关联 sys_user 查询操作人名称
     *
     * @param projectId 项目ID
     * @return 状态变更记录列表（含 operatorName 扩展字段）
     */
    List<BidProjectStatusLog> selectStatusLogsByProjectId(@Param("projectId") Long projectId);
}
