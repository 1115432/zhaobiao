package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidCheckReport;
import org.apache.ibatis.annotations.Param;

/**
 * 合规检查报告 数据层
 * 对应表：bid_check_report
 * 提供检查报告的CRUD及按项目/状态查询
 *
 * @author system
 */
public interface BidCheckReportMapper
{
    /**
     * 按主键查询检查报告
     *
     * @param id 主键ID
     * @return 检查报告
     */
    BidCheckReport selectBidCheckReportById(@Param("id") Long id);

    /**
     * 按项目ID查询检查报告列表
     *
     * @param projectId 项目ID
     * @return 检查报告列表
     */
    List<BidCheckReport> selectBidCheckReportByProjectId(@Param("projectId") Long projectId);

    /**
     * 按条件查询检查报告列表
     *
     * @param checkStatus 检查状态，传null时不过滤
     * @return 检查报告列表
     */
    List<BidCheckReport> selectBidCheckReportList(@Param("checkStatus") String checkStatus);

    /**
     * 新增检查报告
     *
     * @param record 检查报告实体
     * @return 影响行数
     */
    int insertBidCheckReport(BidCheckReport record);

    /**
     * 更新检查报告
     * 仅更新非空字段
     *
     * @param record 检查报告实体（id必填）
     * @return 影响行数
     */
    int updateBidCheckReport(BidCheckReport record);

    /**
     * 更新检查状态
     *
     * @param id          主键ID
     * @param checkStatus 新状态
     * @return 影响行数
     */
    int updateCheckStatus(@Param("id") Long id, @Param("checkStatus") String checkStatus);

    /**
     * 逻辑删除检查报告
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteBidCheckReportById(@Param("id") Long id);
}
