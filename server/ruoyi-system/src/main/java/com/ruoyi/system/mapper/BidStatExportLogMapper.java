package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidStatExportLog;

/**
 * 统计导出记录 数据层
 * 对应表：bid_stat_export_log
 * 记录每次数据导出操作的操作人、时间、范围
 *
 * @author system
 */
public interface BidStatExportLogMapper
{
    /**
     * 插入导出记录
     * id 由调用方生成，createTime 默认当前时间
     *
     * @param log 导出记录实体
     * @return 影响行数
     */
    int insertExportLog(BidStatExportLog log);

    /**
     * 查询导出记录列表
     * 按导出时间倒序排列，关联 sys_user 查询操作人名称
     *
     * @return 导出记录列表（含 operatorName 扩展字段）
     */
    List<BidStatExportLog> selectExportLogList();
}
