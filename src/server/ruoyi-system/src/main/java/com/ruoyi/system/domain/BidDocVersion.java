package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 文档版本表 bid_doc_version
 * 存储文档版本历史，支持版本标签、差异对比、版本回滚
 * 每次保存文档或回滚时创建一条版本记录
 *
 * @author system
 */
public class BidDocVersion
{
    /** 主键ID */
    private Long id;

    /** 文档唯一标识 */
    private String docName;

    /** 版本号 */
    private Integer versionNo;

    /** 版本标签（如：提交审批版、终稿） */
    private String versionLabel;

    /** 关联快照ID */
    private Long snapshotId;

    /** 版本内容文本（用于diff对比） */
    private String contentText;

    /** 文件大小 */
    private String fileSize;

    /** 操作人用户ID */
    private Long operatorId;

    /** 操作人姓名 */
    private String operatorName;

    /** 版本备注 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // Getter / Setter
    // ============================================================

    /** 获取主键ID */
    public Long getId()
    {
        return id;
    }

    /** 设置主键ID */
    public void setId(Long id)
    {
        this.id = id;
    }

    /** 获取文档唯一标识 */
    public String getDocName()
    {
        return docName;
    }

    /** 设置文档唯一标识 */
    public void setDocName(String docName)
    {
        this.docName = docName;
    }

    /** 获取版本号 */
    public Integer getVersionNo()
    {
        return versionNo;
    }

    /** 设置版本号 */
    public void setVersionNo(Integer versionNo)
    {
        this.versionNo = versionNo;
    }

    /** 获取版本标签 */
    public String getVersionLabel()
    {
        return versionLabel;
    }

    /** 设置版本标签 */
    public void setVersionLabel(String versionLabel)
    {
        this.versionLabel = versionLabel;
    }

    /** 获取关联快照ID */
    public Long getSnapshotId()
    {
        return snapshotId;
    }

    /** 设置关联快照ID */
    public void setSnapshotId(Long snapshotId)
    {
        this.snapshotId = snapshotId;
    }

    /** 获取版本内容文本 */
    public String getContentText()
    {
        return contentText;
    }

    /** 设置版本内容文本 */
    public void setContentText(String contentText)
    {
        this.contentText = contentText;
    }

    /** 获取文件大小 */
    public String getFileSize()
    {
        return fileSize;
    }

    /** 设置文件大小 */
    public void setFileSize(String fileSize)
    {
        this.fileSize = fileSize;
    }

    /** 获取操作人用户ID */
    public Long getOperatorId()
    {
        return operatorId;
    }

    /** 设置操作人用户ID */
    public void setOperatorId(Long operatorId)
    {
        this.operatorId = operatorId;
    }

    /** 获取操作人姓名 */
    public String getOperatorName()
    {
        return operatorName;
    }

    /** 设置操作人姓名 */
    public void setOperatorName(String operatorName)
    {
        this.operatorName = operatorName;
    }

    /** 获取版本备注 */
    public String getRemark()
    {
        return remark;
    }

    /** 设置版本备注 */
    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    /** 获取创建时间 */
    public Date getCreateTime()
    {
        return createTime;
    }

    /** 设置创建时间 */
    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    @Override
    public String toString()
    {
        return "BidDocVersion{id=" + id
                + ", docName='" + docName + '\''
                + ", versionNo=" + versionNo
                + ", versionLabel='" + versionLabel + '\'' + '}';
    }
}
