package com.ai.parse.dao;

import com.ai.parse.entity.DocInfo;

/**
 * 文档信息DAO接口
 * 提供文档信息的CRUD操作
 */
public interface DocInfoDao {

    /**
     * 插入文档信息
     * @param docInfo 文档信息实体
     * @return 影响行数
     */
    int insert(DocInfo docInfo);

    /**
     * 根据ID查询文档信息
     * @param id 文档ID
     * @return 文档信息实体
     */
    DocInfo selectById(Long id);
}
