package com.ai.parse.dao;

import com.ai.parse.entity.BidProject;
import java.util.List;

/**
 * 投标项目DAO接口
 * 提供投标项目信息的CRUD操作
 */
public interface BidProjectDao {

    /**
     * 插入投标项目信息
     * @param bidProject 投标项目实体
     * @return 影响行数
     */
    int insert(BidProject bidProject);

    /**
     * 更新投标项目信息
     * @param bidProject 投标项目实体
     * @return 影响行数
     */
    int update(BidProject bidProject);

    /**
     * 根据ID查询投标项目
     * @param id 项目ID
     * @return 投标项目实体
     */
    BidProject selectById(Long id);

    /**
     * 查询全表项目列表（id+project_name），供LLM匹配去重
     * @return 项目列表（仅含id和projectName）
     */
    List<BidProject> selectAll();

    /**
     * 分页查询项目列表
     * @param offset 偏移量
     * @param size 每页条数
     * @return 项目列表
     */
    List<BidProject> selectPage(int offset, int size);

    /**
     * 查询项目总数
     * @return 总条数
     */
    int countAll();
}
