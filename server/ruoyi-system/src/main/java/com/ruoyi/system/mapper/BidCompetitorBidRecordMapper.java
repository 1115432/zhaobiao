package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidCompetitorBidRecord;

/**
 * 竞争对手投标记录 Mapper
 * 对应表：bid_competitor_bid_record
 */
public interface BidCompetitorBidRecordMapper
{
    /**
     * 查询指定竞争对手最近的投标记录
     *
     * @param competitorId 竞争对手主键
     * @param limit        返回条数限制
     * @return 投标记录列表
     */
    List<BidCompetitorBidRecord> selectRecentRecords(@Param("competitorId") Long competitorId,
                                                     @Param("limit") int limit);

    /**
     * 查询竞争对手投标记录列表
     *
     * @param competitorId 竞争对手主键
     * @return 投标记录列表
     */
    List<BidCompetitorBidRecord> selectRecordList(@Param("competitorId") Long competitorId);

    /**
     * 新增竞争对手投标记录
     *
     * @param record 投标记录实体
     * @return 影响行数
     */
    int insertRecord(BidCompetitorBidRecord record);

    /**
     * 删除竞争对手投标记录
     *
     * @param recordId 投标记录主键
     * @return 影响行数
     */
    int deleteRecordById(@Param("id") Long recordId);
}
