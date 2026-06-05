package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidCollabDocumentSnapshot;
import org.apache.ibatis.annotations.Param;

/**
 * 文档快照 数据层
 * 对应表：bid_collab_document_snapshot
 * 存储Yjs文档的二进制快照数据
 *
 * @author system
 */
public interface BidCollabDocumentSnapshotMapper
{
    /**
     * 新增文档快照
     *
     * @param snapshot 快照实体
     * @return 影响行数
     */
    int insertSnapshot(BidCollabDocumentSnapshot snapshot);

    /**
     * 按文档标识查询快照列表（按版本号降序）
     *
     * @param docName 文档唯一标识
     * @return 快照列表
     */
    List<BidCollabDocumentSnapshot> selectByDocName(@Param("docName") String docName);

    /**
     * 按文档标识和版本号查询快照
     *
     * @param docName 文档唯一标识
     * @param version 版本号
     * @return 快照实体
     */
    BidCollabDocumentSnapshot selectByDocNameAndVersion(@Param("docName") String docName,
                                                         @Param("version") Integer version);

    /**
     * 按主键查询快照
     *
     * @param id 快照ID
     * @return 快照实体
     */
    BidCollabDocumentSnapshot selectById(@Param("id") Long id);
}
