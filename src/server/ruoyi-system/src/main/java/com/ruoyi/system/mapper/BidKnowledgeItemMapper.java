package com.ruoyi.system.mapper;

import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidKnowledgeItem;

/**
 * 知识条目 Mapper
 * 对应表：bid_knowledge_item
 * 负责知识库档案、案例、标准、素材等条目的持久化操作
 *
 * 功能覆盖：
 * 1. 基础 CRUD
 * 2. 条件分页查询（按类型、行业、状态、关键字、时间范围）
 * 3. 归档快照查重（source_id 唯一）
 * 4. 引用次数累计
 * 5. 素材有效期预警查询
 * 6. 关键词检索（支持限定类型与返回数量）
 */
public interface BidKnowledgeItemMapper
{
    /**
     * 按主键查询知识条目详情
     *
     * @param id 知识条目主键
     * @return 知识条目实体
     */
    BidKnowledgeItem selectKnowledgeItemById(@Param("id") Long id);

    /**
     * 条件查询知识条目列表
     * 支持按类型、行业、状态、关键字、创建时间范围过滤
     *
     * @param filter    条件实体（itemType/industry/status 可在其中赋值）
     * @param keyword   标题/亮点模糊搜索关键字
     * @param startTime 创建时间起（可为空）
     * @param endTime   创建时间止（可为空）
     * @return 知识条目列表
     */
    List<BidKnowledgeItem> selectKnowledgeItemList(@Param("filter") BidKnowledgeItem filter,
                                                   @Param("keyword") String keyword,
                                                   @Param("startTime") Date startTime,
                                                   @Param("endTime") Date endTime);

    /**
     * 查询指定项目归档生成的档案条目
     * 用户项目归档流程避免重复入库
     *
     * @param projectId 项目主键
     * @return 档案条目，未入库返回 null
     */
    BidKnowledgeItem selectArchiveBySource(@Param("projectId") Long projectId);

    /**
     * 新增知识条目
     *
     * @param item 知识条目实体
     * @return 影响行数
     */
    int insertKnowledgeItem(BidKnowledgeItem item);

    /**
     * 更新知识条目信息
     *
     * @param item 知识条目实体
     * @return 影响行数
     */
    int updateKnowledgeItem(BidKnowledgeItem item);

    /**
     * 删除知识条目
     *
     * @param id 知识条目主键
     * @return 影响行数
     */
    int deleteKnowledgeItemById(@Param("id") Long id);

    /**
     * 更新知识条目状态
     *
     * @param id     知识条目主键
     * @param status 新状态
     * @return 影响行数
     */
    int updateKnowledgeItemStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 调整知识条目引用次数
     *
     * @param id    知识条目主键
     * @param delta 引用次数增量（可为负数）
     * @return 影响行数
     */
    int updateKnowledgeItemRefCount(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 查询在指定天数内到期的素材条目
     * 用于素材到期提醒任务
     *
     * @param days 提前天数
     * @return 素材条目列表
     */
    List<BidKnowledgeItem> selectMaterialsWillExpire(@Param("days") int days);

    /**
     * 关键词检索知识条目
     *
     * @param keyword  关键词
     * @param itemType 类型过滤，可为空
     * @param limit    返回数量限制
     * @return 匹配的知识条目列表
     */
    List<BidKnowledgeItem> selectTopByKeyword(@Param("keyword") String keyword,
                                              @Param("itemType") String itemType,
                                              @Param("limit") int limit);
}
