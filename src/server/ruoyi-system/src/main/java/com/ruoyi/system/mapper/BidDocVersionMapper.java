package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidDocVersion;
import org.apache.ibatis.annotations.Param;

/**
 * 文档版本 数据层
 * 对应表：bid_doc_version
 * 提供版本CRUD及标签更新
 *
 * @author system
 */
public interface BidDocVersionMapper
{
    /**
     * 新增版本记录
     *
     * @param version 版本实体
     * @return 影响行数
     */
    int insertVersion(BidDocVersion version);

    /**
     * 按文档标识查询版本列表（按版本号降序）
     *
     * @param docName 文档唯一标识
     * @return 版本列表
     */
    List<BidDocVersion> selectByDocName(@Param("docName") String docName);

    /**
     * 按主键查询版本
     *
     * @param id 版本ID
     * @return 版本实体
     */
    BidDocVersion selectByVersionId(@Param("id") Long id);

    /**
     * 更新版本标签和备注
     *
     * @param id 版本ID
     * @param versionLabel 版本标签
     * @param remark 版本备注
     * @return 影响行数
     */
    int updateLabel(@Param("id") Long id,
                    @Param("versionLabel") String versionLabel,
                    @Param("remark") String remark);

    /**
     * 获取指定文档的最大版本号
     * 用于确保新版本号始终递增，避免版本号重复
     *
     * @param docName 文档唯一标识
     * @return 最大版本号，无版本记录则返回null
     */
    Integer selectMaxVersionNo(@Param("docName") String docName);
}
