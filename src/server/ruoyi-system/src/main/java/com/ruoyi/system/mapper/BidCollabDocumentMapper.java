package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidCollabDocument;
import org.apache.ibatis.annotations.Param;

/**
 * 协同文档 数据层
 * 对应表：bid_collab_document
 * 提供文档CRUD及按项目查询
 *
 * @author system
 */
public interface BidCollabDocumentMapper
{
    /**
     * 新增协同文档
     *
     * @param document 文档实体
     * @return 影响行数
     */
    int insertDocument(BidCollabDocument document);

    /**
     * 按文档唯一标识查询
     *
     * @param docName 文档唯一标识
     * @return 文档实体
     */
    BidCollabDocument selectByDocName(@Param("docName") String docName);

    /**
     * 按项目ID查询文档列表
     *
     * @param projectId 项目ID
     * @return 文档列表
     */
    List<BidCollabDocument> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 查询所有文档列表（含项目名称关联）
     *
     * @return 文档列表
     */
    List<BidCollabDocument> selectAll();

    /**
     * 更新文档版本号
     *
     * @param docName 文档唯一标识
     * @param currentVersion 新版本号
     * @param updatedBy 修改人
     * @return 影响行数
     */
    int updateVersion(@Param("docName") String docName,
                      @Param("currentVersion") Integer currentVersion,
                      @Param("updatedBy") String updatedBy);

    /**
     * 逻辑删除文档
     *
     * @param docName 文档唯一标识
     * @return 影响行数
     */
    int deleteDocument(@Param("docName") String docName);
}
