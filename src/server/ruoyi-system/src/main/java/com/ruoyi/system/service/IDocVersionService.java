package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.BidDocVersion;

/**
 * 版本管理服务接口
 * 涵盖版本历史查询、版本详情、差异对比、版本回滚、版本标签
 * 与BidCollabDocumentSnapshotMapper联动获取快照数据
 *
 * @author system
 */
public interface IDocVersionService
{
    /**
     * 获取版本历史列表
     *
     * @param docName 文档唯一标识
     * @return 版本列表（按版本号降序）
     */
    List<BidDocVersion> listVersions(String docName);

    /**
     * 获取版本详情
     *
     * @param id 版本ID
     * @return 版本实体
     */
    BidDocVersion getVersion(Long id);

    /**
     * 版本差异对比
     * 核心业务规则：
     *   1. 查询两个版本记录
     *   2. 获取两个版本的内容文本
     *   3. 执行文本diff算法，生成差异结果
     *
     * @param versionId1 版本ID1
     * @param versionId2 版本ID2
     * @return 差异内容（新增行/删除行/不变行）
     */
    Map<String, Object> compareVersions(Long versionId1, Long versionId2);

    /**
     * 回滚至指定版本
     * 核心业务规则：
     *   1. 查询目标版本记录
     *   2. 获取目标版本的快照数据
     *   3. 将快照数据恢复为当前文档内容
     *   4. 递增版本号，创建新版本记录（标记为回滚操作）
     *   5. 更新文档当前版本号
     *
     * @param docName 文档唯一标识
     * @param versionId 目标版本ID
     * @param operatorId 操作人用户ID
     * @param operatorName 操作人姓名
     * @return 新版本实体
     */
    BidDocVersion rollbackVersion(String docName, Long versionId,
                                   Long operatorId, String operatorName);

    /**
     * 添加版本标签
     *
     * @param id 版本ID
     * @param versionLabel 版本标签
     * @param remark 版本备注
     * @return 是否成功
     */
    boolean addVersionLabel(Long id, String versionLabel, String remark);
}
