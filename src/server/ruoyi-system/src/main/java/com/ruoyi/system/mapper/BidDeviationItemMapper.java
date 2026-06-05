package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidDeviationItem;
import org.apache.ibatis.annotations.Param;

/**
 * 偏离表项 数据层
 * 对应表：bid_deviation_item
 * 提供偏离项的CRUD及按项目/偏离类型查询
 *
 * @author system
 */
public interface BidDeviationItemMapper
{
    /**
     * 按主键查询偏离项
     *
     * @param id 主键ID
     * @return 偏离项
     */
    BidDeviationItem selectBidDeviationItemById(@Param("id") Long id);

    /**
     * 按项目ID查询偏离项列表
     *
     * @param projectId 项目ID
     * @return 偏离项列表
     */
    List<BidDeviationItem> selectBidDeviationItemByProjectId(@Param("projectId") Long projectId);

    /**
     * 按偏离类型查询偏离项列表
     *
     * @param projectId     项目ID
     * @param deviationType 偏离类型，传null时不过滤
     * @return 偏离项列表
     */
    List<BidDeviationItem> selectBidDeviationItemList(
            @Param("projectId") Long projectId,
            @Param("deviationType") String deviationType);

    /**
     * 新增偏离项
     *
     * @param record 偏离项实体
     * @return 影响行数
     */
    int insertBidDeviationItem(BidDeviationItem record);

    /**
     * 批量新增偏离项
     * 用于AI解析后一次性写入全部偏离项
     *
     * @param list 偏离项列表
     * @return 影响行数
     */
    int batchInsertBidDeviationItem(@Param("list") List<BidDeviationItem> list);

    /**
     * 更新偏离项
     *
     * @param record 偏离项实体（id必填）
     * @return 影响行数
     */
    int updateBidDeviationItem(BidDeviationItem record);

    /**
     * 逻辑删除偏离项
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteBidDeviationItemById(@Param("id") Long id);

    /**
     * 按项目ID删除全部偏离项
     * 用于重新生成偏离表时先清除旧数据
     *
     * @param projectId 项目ID
     * @return 影响行数
     */
    int deleteBidDeviationItemByProjectId(@Param("projectId") Long projectId);
}
