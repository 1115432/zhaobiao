package com.ai.parse.dao;

import com.ai.parse.entity.BidBasicInfo;

/**
 * 招标基础关键信息DAO接口
 * 提供基础信息的插入、更新和查询操作
 * 支持追加提问时的更新合并（update方法）
 */
public interface BidBasicInfoDao {

    /**
     * 插入基础信息
     * 首次提取入库时调用，自增主键回填到实体
     * @param bidBasicInfo 基础信息实体
     * @return 影响行数
     */
    int insert(BidBasicInfo bidBasicInfo);

    /**
     * 更新基础信息（追加合并用）
     * 追加提问时，新识别的字段补充到已有记录中，不覆盖已有数据
     * @param bidBasicInfo 基础信息实体
     * @return 影响行数
     */
    int update(BidBasicInfo bidBasicInfo);

    /**
     * 按项目ID查询基础信息
     * 用于项目详情展示和提取入库时的去重判断
     * @param projectId 项目ID
     * @return 基础信息实体，不存在返回null
     */
    BidBasicInfo selectByProjectId(Long projectId);
}
