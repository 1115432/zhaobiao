package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 文档快照表 bid_collab_document_snapshot
 * 存储Yjs文档的二进制快照数据，用于版本管理和断线重连
 * 每次保存文档时创建一条快照记录
 *
 * @author system
 */
public class BidCollabDocumentSnapshot
{
    /** 主键ID */
    private Long id;

    /** 文档唯一标识 */
    private String docName;

    /** Yjs文档快照（二进制） */
    private byte[] snapshotData;

    /** 快照版本号 */
    private Integer version;

    /** 快照时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdTime;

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

    /** 获取Yjs文档快照数据 */
    public byte[] getSnapshotData()
    {
        return snapshotData;
    }

    /** 设置Yjs文档快照数据 */
    public void setSnapshotData(byte[] snapshotData)
    {
        this.snapshotData = snapshotData;
    }

    /** 获取快照版本号 */
    public Integer getVersion()
    {
        return version;
    }

    /** 设置快照版本号 */
    public void setVersion(Integer version)
    {
        this.version = version;
    }

    /** 获取快照时间 */
    public Date getCreatedTime()
    {
        return createdTime;
    }

    /** 设置快照时间 */
    public void setCreatedTime(Date createdTime)
    {
        this.createdTime = createdTime;
    }

    @Override
    public String toString()
    {
        return "BidCollabDocumentSnapshot{id=" + id
                + ", docName='" + docName + '\''
                + ", version=" + version + '}';
    }
}
