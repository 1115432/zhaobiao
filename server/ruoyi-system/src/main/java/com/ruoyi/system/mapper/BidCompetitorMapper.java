package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidCompetitor;

/**
 * 竞争对手档案 Mapper
 * 对应表：bid_competitor
 * 提供竞争对手档案的 CRUD、条件查询及唯一性校验能力
 */
public interface BidCompetitorMapper
{
    /**
     * 按主键查询竞争对手档案
     *
     * @param id 竞争对手主键
     * @return 竞争对手实体
     */
    BidCompetitor selectCompetitorById(@Param("id") Long id);

    /**
     * 条件查询竞争对手列表
     * 支持按关键字（企业名称/行业标签）与行业过滤
     *
     * @param keyword 模糊搜索关键字
     * @param industry 行业编码
     * @return 竞争对手列表
     */
    List<BidCompetitor> selectCompetitorList(@Param("keyword") String keyword,
                                             @Param("industry") String industry);

    /**
     * 新增竞争对手档案
     *
     * @param competitor 竞争对手实体
     * @return 影响行数
     */
    int insertCompetitor(BidCompetitor competitor);

    /**
     * 更新竞争对手信息
     *
     * @param competitor 竞争对手实体
     * @return 影响行数
     */
    int updateCompetitor(BidCompetitor competitor);

    /**
     * 删除竞争对手档案
     *
     * @param id 竞争对手主键
     * @return 影响行数
     */
    int deleteCompetitorById(@Param("id") Long id);

    /**
     * 校验企业名称唯一性
     *
     * @param companyName 企业名称
     * @param excludeId   排除的主键（编辑场景）
     * @return 与名称重复的数量
     */
    int countByCompanyName(@Param("companyName") String companyName,
                           @Param("excludeId") Long excludeId);

    /**
     * 查询竞争对手参标统计
     * 返回字段：competitorId/totalTimes/winTimes
     *
     * @param competitorIds 竞争对手ID集合
     * @return 统计列表
     */
    List<Map<String, Object>> selectCompetitorStats(@Param("ids") List<Long> competitorIds);
}
