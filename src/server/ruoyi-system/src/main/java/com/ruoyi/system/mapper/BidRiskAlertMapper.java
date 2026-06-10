package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidRiskAlert;
import org.apache.ibatis.annotations.Param;

/**
 * 风险预警 数据层
 * 对应表：bid_risk_alert
 * 提供风险预警的CRUD及按项目/等级/状态查询
 *
 * @author system
 */
public interface BidRiskAlertMapper
{
    /**
     * 按主键查询风险预警
     *
     * @param id 主键ID
     * @return 风险预警
     */
    BidRiskAlert selectBidRiskAlertById(@Param("id") Long id);

    /**
     * 按项目ID查询风险预警列表
     *
     * @param projectId 项目ID
     * @return 风险预警列表
     */
    List<BidRiskAlert> selectBidRiskAlertByProjectId(@Param("projectId") Long projectId);

    /**
     * 按解析结果ID查询风险预警列表
     *
     * @param parseResultId 解析结果ID
     * @return 风险预警列表
     */
    List<BidRiskAlert> selectBidRiskAlertByParseResultId(@Param("parseResultId") Long parseResultId);

    /**
     * 按条件查询风险预警列表
     * 支持按风险类型、等级、处理状态筛选
     *
     * @param riskType  风险类型，传null时不过滤
     * @param riskLevel 风险等级，传null时不过滤
     * @param status    处理状态，传null时不过滤
     * @return 风险预警列表
     */
    List<BidRiskAlert> selectBidRiskAlertList(
            @Param("riskType") String riskType,
            @Param("riskLevel") String riskLevel,
            @Param("status") String status);

    /**
     * 新增风险预警
     *
     * @param record 风险预警实体
     * @return 影响行数
     */
    int insertBidRiskAlert(BidRiskAlert record);

    /**
     * 更新风险预警
     *
     * @param record 风险预警实体（id必填）
     * @return 影响行数
     */
    int updateBidRiskAlert(BidRiskAlert record);

    /**
     * 更新处理状态
     *
     * @param id        主键ID
     * @param status    新处理状态
     * @param handlerId 处理人ID
     * @return 影响行数
     */
    int updateRiskStatus(@Param("id") Long id,
                         @Param("status") String status,
                         @Param("handlerId") Long handlerId);

    /**
     * 逻辑删除风险预警
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteBidRiskAlertById(@Param("id") Long id);

    /**
     * 按解析结果ID逻辑删除风险预警
     *
     * @param parseResultId 解析结果ID
     * @return 影响行数
     */
    int deleteByParseResultId(@Param("parseResultId") Long parseResultId);
}
