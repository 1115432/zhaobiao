package com.ruoyi.system.service;

import java.util.Date;
import java.util.List;
import com.ruoyi.system.domain.BidCompetitor;
import com.ruoyi.system.domain.BidCompetitorBidRecord;
import com.ruoyi.system.domain.BidKnowledgeItem;
import com.ruoyi.system.domain.vo.SearchResultVO;

/**
 * 知识库管理服务接口
 * 负责知识条目、竞争对手、素材提醒等业务能力的对外暴露
 */
public interface IKnowledgeService
{
    /**
     * 查询知识条目列表
     *
     * @param filter    条件实体
     * @param keyword   关键字
     * @param startTime 创建时间起
     * @param endTime   创建时间止
     * @return 知识条目列表
     */
    List<BidKnowledgeItem> listKnowledgeItems(BidKnowledgeItem filter, String keyword, Date startTime, Date endTime);

    /**
     * 获取知识条目详情
     *
     * @param id 条目主键
     * @return 知识条目
     */
    BidKnowledgeItem getKnowledgeItem(Long id);

    /**
     * 新增知识条目
     *
     * @param item 知识条目实体
     * @return 新增条目的主键
     */
    Long createKnowledgeItem(BidKnowledgeItem item);

    /**
     * 更新知识条目
     *
     * @param id   条目主键
     * @param item 待更新字段
     */
    void updateKnowledgeItem(Long id, BidKnowledgeItem item);

    /**
     * 删除知识条目
     *
     * @param id 条目主键
     */
    void deleteKnowledgeItem(Long id);

    /**
     * 引用知识条目
     *
     * @param id            条目主键
     * @param projectId     引用项目ID
     * @param referenceScene 引用场景
     * @return 最新引用次数
     */
    int referenceKnowledgeItem(Long id, Long projectId, String referenceScene);

    /**
     * 创建项目归档快照
     *
     * @param projectId 项目主键
     * @param operatorId 操作人
     * @return 档案条目ID
     */
    Long createArchiveSnapshot(Long projectId, Long operatorId);

    /**
     * 关键词检索知识条目
     *
     * @param keyword  关键词
     * @param itemType 类型过滤
     * @param limit    返回数量
     * @return 知识条目列表
     */
    List<BidKnowledgeItem> searchKnowledge(String keyword, String itemType, int limit);

    /**
     * 语义检索（基于项目挂载的 RAG 知识库）
     *
     * @param keyword   检索词
     * @param projectId 项目ID
     * @param limit     返回数量
     * @return 检索结果
     */
    List<SearchResultVO> semanticSearch(String keyword, Long projectId, int limit);

    /**
     * 查询竞争对手档案列表
     *
     * @param keyword 关键字
     * @param industry 行业
     * @return 竞争对手列表
     */
    List<BidCompetitor> listCompetitors(String keyword, String industry);

    /**
     * 获取竞争对手详情
     *
     * @param id 竞争对手主键
     * @return 竞争对手实体
     */
    BidCompetitor getCompetitor(Long id);

    /**
     * 新增竞争对手档案
     *
     * @param competitor 竞争对手实体
     * @return 主键ID
     */
    Long createCompetitor(BidCompetitor competitor);

    /**
     * 更新竞争对手档案
     *
     * @param id         主键
     * @param competitor 待更新字段
     */
    void updateCompetitor(Long id, BidCompetitor competitor);

    /**
     * 删除竞争对手档案
     *
     * @param id 主键
     */
    void deleteCompetitor(Long id);

    /**
     * 新增竞争对手投标记录
     *
     * @param competitorId 竞争对手主键
     * @param record       投标记录
     * @return 记录ID
     */
    Long createCompetitorRecord(Long competitorId, BidCompetitorBidRecord record);

    /**
     * 查询竞争对手投标记录
     *
     * @param competitorId 竞争对手主键
     * @return 投标记录列表
     */
    List<BidCompetitorBidRecord> listCompetitorRecords(Long competitorId);
}
