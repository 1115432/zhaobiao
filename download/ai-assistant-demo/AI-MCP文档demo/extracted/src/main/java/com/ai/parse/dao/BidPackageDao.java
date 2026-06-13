package com.ai.parse.dao;

import com.ai.parse.entity.BidPackage;
import java.util.List;

/**
 * 投标包DAO接口
 * 提供投标包信息的CRUD操作
 */
public interface BidPackageDao {

    /**
     * 插入投标包信息
     * @param bidPackage 投标包实体
     * @return 影响行数
     */
    int insert(BidPackage bidPackage);

    /**
     * 根据项目ID删除所有包
     * @param projectId 项目ID
     * @return 影响行数
     */
    int deleteByProjectId(Long projectId);

    /**
     * 根据项目ID查询包列表
     * @param projectId 项目ID
     * @return 包列表
     */
    List<BidPackage> selectByProjectId(Long projectId);
}
