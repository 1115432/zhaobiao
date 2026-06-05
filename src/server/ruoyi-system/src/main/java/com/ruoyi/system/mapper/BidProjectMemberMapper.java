package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidProjectMember;
import org.apache.ibatis.annotations.Param;

/**
 * 项目成员 数据层
 * 对应表：bid_project_member
 * 承载项目团队成员及角色分配
 *
 * @author system
 */
public interface BidProjectMemberMapper
{
    /**
     * 添加项目成员
     * 写入 bid_project_member 全部字段，id 由调用方生成
     * 唯一约束：同一项目同一用户不可重复添加（uk_project_user）
     *
     * @param member 成员实体
     * @return 影响行数
     */
    int insertProjectMember(BidProjectMember member);

    /**
     * 移除项目成员
     * 按 projectId + userId 删除，防止误删其他项目成员
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     * @return 影响行数
     */
    int deleteProjectMember(@Param("projectId") Long projectId,
                            @Param("userId") Long userId);

    /**
     * 调整成员角色
     * 仅更新 role 字段
     *
     * @param projectId 项目ID
     * @param userId    用户ID
     * @param role      新角色（项目经理/投标专员/技术顾问/财务）
     * @return 影响行数
     */
    int updateMemberRole(@Param("projectId") Long projectId,
                         @Param("userId") Long userId,
                         @Param("role") String role);

    /**
     * 查询项目成员列表
     * 关联 sys_user 查询用户名称和昵称
     * 关联 sys_dept 查询部门名称
     *
     * @param projectId 项目ID
     * @return 成员列表（含扩展字段 userName/nickName/deptName）
     */
    List<BidProjectMember> selectMembersByProjectId(@Param("projectId") Long projectId);

    /**
     * 查询项目成员用户ID列表
     * 用于 DeadlineWarningJob 预警推送，获取项目所有成员的 userId
     *
     * @param projectId 项目ID
     * @return 用户ID列表
     */
    List<Long> selectUserIdsByProjectId(@Param("projectId") Long projectId);

    /**
     * 统计项目经理数量
     * 用于添加成员时校验唯一项目经理约束
     * 同一项目仅允许一个项目经理
     *
     * @param projectId 项目ID
     * @return 项目经理数量
     */
    int countProjectManagers(@Param("projectId") Long projectId);

    /**
     * 校验用户是否为项目成员
     * 用于 IDOR 权限校验，判断用户是否有权访问项目数据
     *
     * @param userId    用户ID
     * @param projectId 项目ID
     * @return 成员记录数（0=非成员，>0=成员）
     */
    int checkUserIsMember(@Param("userId") Long userId, @Param("projectId") Long projectId);
}
