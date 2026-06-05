package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidCollabComment;
import org.apache.ibatis.annotations.Param;

/**
 * 协同批注 数据层
 * 对应表：bid_collab_comment
 * 提供批注CRUD及状态更新
 *
 * @author system
 */
public interface BidCollabCommentMapper
{
    /**
     * 新增批注
     *
     * @param comment 批注实体
     * @return 影响行数
     */
    int insertComment(BidCollabComment comment);

    /**
     * 按文档标识查询批注列表（按创建时间升序）
     *
     * @param docName 文档唯一标识
     * @return 批注列表
     */
    List<BidCollabComment> selectByDocName(@Param("docName") String docName);

    /**
     * 按主键查询批注
     *
     * @param id 批注ID
     * @return 批注实体
     */
    BidCollabComment selectById(@Param("id") Long id);

    /**
     * 更新批注状态为已解决
     *
     * @param id 批注ID
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id);

    /**
     * 逻辑删除批注
     *
     * @param id 批注ID
     * @return 影响行数
     */
    int deleteComment(@Param("id") Long id);
}
