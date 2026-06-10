package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidComplianceItem;
import org.apache.ibatis.annotations.Param;

/**
 * 合规审查项 数据层
 * 对应表：bid_compliance_item
 * 提供合规审查项的CRUD及按项目/类别/状态查询
 *
 * @author system
 */
public interface BidComplianceItemMapper
{
    /**
     * 按主键查询合规审查项
     *
     * @param id 主键ID
     * @return 合规审查项
     */
    BidComplianceItem selectBidComplianceItemById(@Param("id") Long id);

    /**
     * 按项目ID查询合规审查项列表
     *
     * @param projectId 项目ID
     * @return 合规审查项列表
     */
    List<BidComplianceItem> selectBidComplianceItemByProjectId(@Param("projectId") Long projectId);

    /**
     * 按条件查询合规审查项列表
     *
     * @param projectId 项目ID
     * @param category  审查类别，传null时不过滤
     * @param status    合规状态，传null时不过滤
     * @return 合规审查项列表
     */
    List<BidComplianceItem> selectBidComplianceItemList(
            @Param("projectId") Long projectId,
            @Param("category") String category,
            @Param("status") String status);

    /**
     * 新增合规审查项
     *
     * @param record 合规审查项实体
     * @return 影响行数
     */
    int insertBidComplianceItem(BidComplianceItem record);

    /**
     * 批量新增合规审查项
     * 用于AI检查后一次性写入全部审查项
     *
     * @param list 合规审查项列表
     * @return 影响行数
     */
    int batchInsertBidComplianceItem(@Param("list") List<BidComplianceItem> list);

    /**
     * 更新合规审查项
     *
     * @param record 合规审查项实体（id必填）
     * @return 影响行数
     */
    int updateBidComplianceItem(BidComplianceItem record);

    /**
     * 逻辑删除合规审查项
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteBidComplianceItemById(@Param("id") Long id);

    /**
     * 按项目ID删除全部合规审查项
     * 用于重新审查时先清除旧数据
     *
     * @param projectId 项目ID
     * @return 影响行数
     */
    int deleteBidComplianceItemByProjectId(@Param("projectId") Long projectId);

    /**
     * 按解析结果ID逻辑删除合规审查项
     *
     * @param parseResultId 解析结果ID
     * @return 影响行数
     */
    int deleteByParseResultId(@Param("parseResultId") Long parseResultId);

    /**
     * 按检查报告ID查询合规项列表
     */
    List<BidComplianceItem> selectByCheckReportId(@Param("checkReportId") Long checkReportId);

    /**
     * 统计指定检查报告下未修复的高危问题数（status=fail）
     */
    int countUnfixedHighIssues(@Param("checkReportId") Long checkReportId);
}
