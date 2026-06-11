package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidCollabComment;
import com.ruoyi.system.domain.BidCollabDocument;
import com.ruoyi.system.domain.BidCollabTask;
import com.ruoyi.system.domain.BidProject;

/**
 * 协同编辑服务接口
 * 涵盖文档管理、批注管理、任务管理、在线成员感知
 * 与IBidMessageService联动推送协同消息，与BidTodoTaskMapper联动创建待办
 *
 * @author system
 */
public interface ICollabEditService
{
    /**
     * 创建协同文档
     * 若docName已存在则返回已有文档
     *
     * @param document 文档实体（docName必填）
     * @return 文档实体
     */
    BidCollabDocument createDocument(BidCollabDocument document);

    /**
     * 获取项目列表（用于协同编辑项目选择下拉框）
     * 从bid_project表查询所有项目
     *
     * @return 项目列表
     */
    List<BidProject> listProjects();

    /**
     * 获取项目下文件列表
     *
     * @param projectId 项目ID
     * @return 文档列表
     */
    List<BidCollabDocument> listDocuments(Long projectId);

    /**
     * 保存文档（触发版本快照）
     * 核心业务规则：
     *   1. 根据docName查询文档记录，不存在则创建
     *   2. 保存文档快照（Yjs二进制数据）
     *   3. 递增文档当前版本号
     *   4. 创建版本记录
     *   5. 更新文档最后修改人和修改时间
     *
     * @param docName 文档唯一标识
     * @param contentText 文档内容文本（用于diff对比）
     * @param snapshotData Yjs快照二进制数据
     * @param operatorId 操作人用户ID
     * @param operatorName 操作人姓名
     * @return 保存后的文档实体
     */
    BidCollabDocument saveDocument(String docName, String contentText,
                                    byte[] snapshotData, Long operatorId,
                                    String operatorName);

    /**
     * 获取评论批注列表
     *
     * @param docName 文档唯一标识
     * @return 批注列表
     */
    List<BidCollabComment> listComments(String docName);

    /**
     * 提交评论批注
     * 核心业务规则：
     *   1. 校验文档是否存在
     *   2. 保存批注记录，状态=待解决
     *   3. 若批注中@了用户 → 调用IBidMessageService推送协同消息
     *
     * @param comment 批注实体
     * @return 批注ID
     */
    Long addComment(BidCollabComment comment);

    /**
     * 标记评论为已解决
     *
     * @param id 批注ID
     * @return 是否成功
     */
    boolean resolveComment(Long id);

    /**
     * 获取协同任务列表
     *
     * @param docName 文档唯一标识
     * @return 任务列表
     */
    List<BidCollabTask> listTasks(String docName);

    /**
     * 创建协同任务
     * 核心业务规则：
     *   1. 校验文档是否存在
     *   2. 保存任务记录，状态=待处理
     *   3. 调用BidTodoTaskMapper为指派人创建待办
     *   4. 调用IBidMessageService推送协同任务消息
     *
     * @param task 任务实体
     * @return 任务ID
     */
    Long addTask(BidCollabTask task);

    /**
     * 更新任务状态
     *
     * @param taskId 任务ID
     * @param status 新状态
     * @return 是否成功
     */
    boolean updateTaskStatus(Long taskId, Integer status);

    /**
     * 获取文档最新内容
     * 从版本记录中获取最新版本的contentText，用于加载文档时回显内容
     *
     * @param docName 文档唯一标识
     * @return 最新版本的内容文本，无版本记录则返回空字符串
     */
    String getLatestContent(String docName);

    /**
     * 获取在线成员列表
     * 当前通过查询最近心跳的在线成员记录实现
     *
     * @param docName 文档唯一标识
     * @return 在线成员用户名列表
     */
    List<String> listOnlineMembers(String docName);
}
