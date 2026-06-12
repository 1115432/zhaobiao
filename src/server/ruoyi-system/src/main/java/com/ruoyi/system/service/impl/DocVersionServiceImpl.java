package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidCollabDocument;
import com.ruoyi.system.domain.BidCollabDocumentSnapshot;
import com.ruoyi.system.domain.BidDocVersion;
import com.ruoyi.system.mapper.BidCollabDocumentMapper;
import com.ruoyi.system.mapper.BidCollabDocumentSnapshotMapper;
import com.ruoyi.system.mapper.BidDocVersionMapper;
import com.ruoyi.system.service.IDocVersionService;

/**
 * 版本管理服务实现
 * 涵盖版本历史查询、版本详情、差异对比、版本回滚、版本标签
 * 使用逐行文本对比算法实现diff
 *
 * @author system
 */
@Service
public class DocVersionServiceImpl implements IDocVersionService
{
    private static final Logger log = LoggerFactory.getLogger(DocVersionServiceImpl.class);

    @Autowired
    private BidDocVersionMapper versionMapper;

    @Autowired
    private BidCollabDocumentMapper documentMapper;

    @Autowired
    private BidCollabDocumentSnapshotMapper snapshotMapper;

    /**
     * 获取版本历史列表
     *
     * @param docName 文档唯一标识
     * @return 版本列表（按版本号降序）
     */
    @Override
    public List<BidDocVersion> listVersions(String docName)
    {
        return versionMapper.selectByDocName(docName);
    }

    /**
     * 获取版本详情
     *
     * @param id 版本ID
     * @return 版本实体
     */
    @Override
    public BidDocVersion getVersion(Long id)
    {
        return versionMapper.selectByVersionId(id);
    }

    /**
     * 版本差异对比
     * 使用逐行文本对比算法，生成差异结果
     *
     * @param versionId1 版本ID1
     * @param versionId2 版本ID2
     * @return 差异内容
     */
    @Override
    public Map<String, Object> compareVersions(Long versionId1, Long versionId2)
    {
        // 第一步：查询两个版本记录
        BidDocVersion v1 = versionMapper.selectByVersionId(versionId1);
        BidDocVersion v2 = versionMapper.selectByVersionId(versionId2);
        if (v1 == null || v2 == null)
        {
            throw new ServiceException("版本记录不存在");
        }

        // 第二步：获取两个版本的内容文本
        String text1 = v1.getContentText() != null ? v1.getContentText() : "";
        String text2 = v2.getContentText() != null ? v2.getContentText() : "";

        // 第三步：执行逐行diff
        String[] lines1 = text1.split("\n");
        String[] lines2 = text2.split("\n");

        List<Map<String, Object>> diffLines = new ArrayList<>();
        int maxLen = Math.max(lines1.length, lines2.length);
        for (int i = 0; i < maxLen; i++)
        {
            Map<String, Object> line = new HashMap<>(4);
            line.put("lineNo", i + 1);
            if (i < lines1.length && i < lines2.length)
            {
                if (lines1[i].equals(lines2[i]))
                {
                    line.put("type", "unchanged");
                    line.put("content", lines1[i]);
                }
                else
                {
                    line.put("type", "changed");
                    line.put("oldContent", lines1[i]);
                    line.put("newContent", lines2[i]);
                }
            }
            else if (i < lines1.length)
            {
                line.put("type", "deleted");
                line.put("content", lines1[i]);
            }
            else
            {
                line.put("type", "added");
                line.put("content", lines2[i]);
            }
            diffLines.add(line);
        }

        // 第四步：组装返回结果（兼容前端版本对比展示）
        Map<String, Object> result = new HashMap<>(8);
        result.put("version1", v1);
        result.put("version2", v2);
        result.put("diffLines", diffLines);
        result.put("totalLines", maxLen);
        // 前端版本对比面板需要的字段
        result.put("oldMeta", "V" + v1.getVersionNo() + " | " + v1.getOperatorName() + " | " + v1.getCreateTime());
        result.put("newMeta", "V" + v2.getVersionNo() + " | " + v2.getOperatorName() + " | " + v2.getCreateTime());
        result.put("oldContent", text1);
        result.put("newContent", text2);
        return result;
    }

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
    @Override
    @Transactional
    public BidDocVersion rollbackVersion(String docName, Long versionId,
                                          Long operatorId, String operatorName)
    {
        // 第一步：查询目标版本记录
        BidDocVersion targetVersion = versionMapper.selectByVersionId(versionId);
        if (targetVersion == null)
        {
            throw new ServiceException("目标版本不存在");
        }

        // 第二步：查询文档当前信息
        BidCollabDocument document = documentMapper.selectByDocName(docName);
        if (document == null)
        {
            throw new ServiceException("文档不存在: " + docName);
        }

        // 第三步：获取目标版本的快照数据
        byte[] snapshotData = null;
        if (targetVersion.getSnapshotId() != null)
        {
            BidCollabDocumentSnapshot snapshot = snapshotMapper.selectById(targetVersion.getSnapshotId());
            if (snapshot != null)
            {
                snapshotData = snapshot.getSnapshotData();
            }
        }

        // 第四步：计算新版本号（使用MAX版本号+1确保单调递增，避免重复版本号）
        Integer maxVersionNo = versionMapper.selectMaxVersionNo(docName);
        int newVersion = (maxVersionNo != null ? maxVersionNo : 0) + 1;

        // 保存新快照（回滚的快照数据）
        // 当snapshotData为null时提供默认空字节数组，避免NOT NULL约束违反
        if (snapshotData == null)
        {
            snapshotData = new byte[0];
        }
        BidCollabDocumentSnapshot newSnapshot = new BidCollabDocumentSnapshot();
        newSnapshot.setDocName(docName);
        newSnapshot.setSnapshotData(snapshotData);
        newSnapshot.setVersion(newVersion);
        snapshotMapper.insertSnapshot(newSnapshot);

        // 创建回滚版本记录
        BidDocVersion rollbackVersion = new BidDocVersion();
        rollbackVersion.setDocName(docName);
        rollbackVersion.setVersionNo(newVersion);
        rollbackVersion.setVersionLabel("回滚至V" + targetVersion.getVersionNo());
        rollbackVersion.setSnapshotId(newSnapshot.getId());
        rollbackVersion.setContentText(targetVersion.getContentText());
        rollbackVersion.setOperatorId(operatorId);
        rollbackVersion.setOperatorName(operatorName);
        rollbackVersion.setRemark("回滚至版本V" + targetVersion.getVersionNo());
        versionMapper.insertVersion(rollbackVersion);

        // 第五步：更新文档当前版本号（确保current_version与最新版本号同步）
        documentMapper.updateVersion(docName, newVersion, operatorName);

        log.info("[版本管理] 回滚文档: docName={}, from V{} to V{}",
                docName, document.getCurrentVersion(), newVersion);
        return rollbackVersion;
    }

    /**
     * 添加版本标签
     *
     * @param id 版本ID
     * @param versionLabel 版本标签
     * @param remark 版本备注
     * @return 是否成功
     */
    @Override
    public boolean addVersionLabel(Long id, String versionLabel, String remark)
    {
        return versionMapper.updateLabel(id, versionLabel, remark) > 0;
    }
}
