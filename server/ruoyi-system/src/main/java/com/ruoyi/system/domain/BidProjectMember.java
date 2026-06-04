package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 项目成员表 bid_project_member
 * 承载项目团队成员及角色分配，支持添加/移除成员、角色调整
 * 同一项目同一用户唯一约束（uk_project_user）
 *
 * @author system
 */
public class BidProjectMember
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 项目ID，关联 bid_project.project_id */
    private Long projectId;

    /** 用户ID，关联 sys_user.user_id */
    private Long userId;

    /**
     * 项目角色
     * 项目经理 / 投标专员 / 技术顾问 / 财务
     * 同一项目仅允许一个项目经理
     */
    private String role;

    /** 加入时间，默认当前时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date joinTime;

    /** 创建时间，默认当前时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // 扩展字段（非数据库列，用于关联查询展示）
    // ============================================================

    /** 用户名称（关联 sys_user 查询） */
    private String userName;

    /** 用户昵称（关联 sys_user 查询） */
    private String nickName;

    /** 所属部门名称（关联 sys_dept 查询） */
    private String deptName;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getRole()
    {
        return role;
    }

    public void setRole(String role)
    {
        this.role = role;
    }

    public Date getJoinTime()
    {
        return joinTime;
    }

    public void setJoinTime(Date joinTime)
    {
        this.joinTime = joinTime;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getDeptName()
    {
        return deptName;
    }

    public void setDeptName(String deptName)
    {
        this.deptName = deptName;
    }

    @Override
    public String toString()
    {
        return "BidProjectMember{id=" + id
                + ", projectId=" + projectId
                + ", userId=" + userId
                + ", role='" + role + '\''
                + ", joinTime=" + joinTime + '}';
    }
}
