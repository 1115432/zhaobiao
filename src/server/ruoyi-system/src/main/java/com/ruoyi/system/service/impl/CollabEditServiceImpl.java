package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidCollabComment;
import com.ruoyi.system.domain.BidCollabDocument;
import com.ruoyi.system.domain.BidCollabDocumentSnapshot;
import com.ruoyi.system.domain.BidCollabTask;
import com.ruoyi.system.domain.BidDocVersion;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidTodoTask;
import com.ruoyi.system.domain.BidUserMessage;
import com.ruoyi.system.mapper.BidCollabCommentMapper;
import com.ruoyi.system.mapper.BidCollabDocumentMapper;
import com.ruoyi.system.mapper.BidCollabDocumentSnapshotMapper;
import com.ruoyi.system.mapper.BidCollabTaskMapper;
import com.ruoyi.system.mapper.BidDocVersionMapper;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.BidTodoTaskMapper;
import com.ruoyi.system.service.IBidMessageService;
import com.ruoyi.system.service.ICollabEditService;

/**
 * 协同编辑服务实现
 * 涵盖文档管理、批注管理、任务管理
 * 事务管理：保存文档、创建任务等涉及多表写入的操作使用@Transactional
 *
 * @author system
 */
@Service
public class CollabEditServiceImpl implements ICollabEditService
{
    private static final Logger log = LoggerFactory.getLogger(CollabEditServiceImpl.class);

    @Autowired
    private BidCollabDocumentMapper documentMapper;

    @Autowired
    private BidCollabDocumentSnapshotMapper snapshotMapper;

    @Autowired
    private BidCollabCommentMapper commentMapper;

    @Autowired
    private BidCollabTaskMapper taskMapper;

    @Autowired
    private BidDocVersionMapper versionMapper;

    @Autowired
    private BidTodoTaskMapper todoTaskMapper;

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private IBidMessageService messageService;

    /**
     * 创建协同文档
     * 若docName已存在则返回已有文档
     *
     * @param document 文档实体
     * @return 文档实体
     */
    @Override
    public BidCollabDocument createDocument(BidCollabDocument document)
    {
        // 第一步：检查文档是否已存在
        BidCollabDocument existing = documentMapper.selectByDocName(document.getDocName());
        if (existing != null)
        {
            return existing;
        }

        // 第二步：设置默认值并插入
        document.setCurrentVersion(1);
        document.setDelFlag("0");
        documentMapper.insertDocument(document);
        log.info("[协同编辑] 创建文档: docName={}, title={}", document.getDocName(), document.getDocTitle());
        return document;
    }

    /**
     * 获取项目列表（用于协同编辑项目选择下拉框）
     * 从bid_project表查询所有项目
     *
     * @return 项目列表
     */
    @Override
    public List<BidProject> listProjects()
    {
        return projectMapper.selectBoardListByStatus(null);
    }

    /**
     * 获取项目下文件列表
     *
     * @param projectId 项目ID
     * @return 文档列表
     */
    @Override
    public List<BidCollabDocument> listDocuments(Long projectId)
    {
        if (projectId != null)
        {
            return documentMapper.selectByProjectId(projectId);
        }
        return documentMapper.selectAll();
    }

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
     * @param contentText 文档内容文本
     * @param snapshotData Yjs快照二进制数据
     * @param operatorId 操作人用户ID
     * @param operatorName 操作人姓名
     * @return 保存后的文档实体
     */
    @Override
    @Transactional
    public BidCollabDocument saveDocument(String docName, String contentText,
                                           byte[] snapshotData, Long operatorId,
                                           String operatorName)
    {
        // 第一步：查询文档记录，不存在则创建
        BidCollabDocument document = documentMapper.selectByDocName(docName);
        if (document == null)
        {
            document = new BidCollabDocument();
            document.setDocName(docName);
            document.setDocTitle(docName);
            document.setCurrentVersion(1);
            document.setCreatedBy(operatorName);
            documentMapper.insertDocument(document);
        }

        // 第二步：计算新版本号（使用MAX版本号+1确保单调递增，避免重复版本号）
        Integer maxVersionNo = versionMapper.selectMaxVersionNo(docName);
        int newVersion = (maxVersionNo != null ? maxVersionNo : 0) + 1;

        // 第三步：保存文档快照
        BidCollabDocumentSnapshot snapshot = new BidCollabDocumentSnapshot();
        snapshot.setDocName(docName);
        snapshot.setSnapshotData(snapshotData);
        snapshot.setVersion(newVersion);
        snapshotMapper.insertSnapshot(snapshot);

        // 第四步：创建版本记录
        BidDocVersion version = new BidDocVersion();
        version.setDocName(docName);
        version.setVersionNo(newVersion);
        version.setSnapshotId(snapshot.getId());
        version.setContentText(contentText);
        version.setOperatorId(operatorId);
        version.setOperatorName(operatorName);
        versionMapper.insertVersion(version);

        // 第五步：更新文档版本号和修改人
        documentMapper.updateVersion(docName, newVersion, operatorName);

        // 第六步：更新返回对象
        document.setCurrentVersion(newVersion);
        document.setUpdatedBy(operatorName);

        log.info("[协同编辑] 保存文档: docName={}, newVersion={}", docName, newVersion);
        return document;
    }

    /**
     * 获取评论批注列表
     *
     * @param docName 文档唯一标识
     * @return 批注列表
     */
    @Override
    public List<BidCollabComment> listComments(String docName)
    {
        return commentMapper.selectByDocName(docName);
    }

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
    @Override
    @Transactional
    public Long addComment(BidCollabComment comment)
    {
        // 第一步：校验文档是否存在
        BidCollabDocument document = documentMapper.selectByDocName(comment.getDocName());
        if (document == null)
        {
            throw new ServiceException("文档不存在: " + comment.getDocName());
        }

        // 第二步：保存批注记录
        commentMapper.insertComment(comment);

        // 第三步：检查是否@了用户，推送协同消息
        // 解析@用户名，向被@的用户推送通知
        String content = comment.getContent();
        if (content != null && content.contains("@"))
        {
            // TODO: 解析@用户名查询用户ID，当前简化处理通知批注所属文档的协作者
            BidUserMessage msg = new BidUserMessage();
            msg.setUserId(comment.getUserId());
            msg.setMessageType("collab");
            msg.setTitle("协同批注通知");
            msg.setContent(comment.getUserName() + " 在文档中批注了您");
            msg.setSourceId(comment.getId());
            msg.setSourceType("collab");
            msg.setSender(comment.getUserName());
            messageService.createMessage(msg);
        }

        log.info("[协同编辑] 新增批注: docName={}, commentId={}", comment.getDocName(), comment.getId());
        return comment.getId();
    }

    /**
     * 标记评论为已解决
     *
     * @param id 批注ID
     * @return 是否成功
     */
    @Override
    public boolean resolveComment(Long id)
    {
        return commentMapper.updateStatus(id) > 0;
    }

    /**
     * 获取协同任务列表
     *
     * @param docName 文档唯一标识
     * @return 任务列表
     */
    @Override
    public List<BidCollabTask> listTasks(String docName)
    {
        return taskMapper.selectByDocName(docName);
    }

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
    @Override
    @Transactional
    public Long addTask(BidCollabTask task)
    {
        // 第一步：校验文档是否存在
        BidCollabDocument document = documentMapper.selectByDocName(task.getDocName());
        if (document == null)
        {
            throw new ServiceException("文档不存在: " + task.getDocName());
        }

        // 第二步：保存任务记录
        taskMapper.insertTask(task);

        // 第三步：为指派人创建待办任务
        BidTodoTask todoTask = new BidTodoTask();
        todoTask.setTaskId(generateId());
        todoTask.setUserId(task.getAssigneeId());
        todoTask.setTaskType("edit");
        todoTask.setTitle(task.getTitle());
        todoTask.setSourceId(task.getId());
        todoTask.setDueTime(task.getDeadline());
        todoTaskMapper.insertTask(todoTask);

        // 第四步：推送协同任务消息
        BidUserMessage msg = new BidUserMessage();
        msg.setUserId(task.getAssigneeId());
        msg.setMessageType("collab");
        msg.setTitle("协同任务通知");
        msg.setContent("您有一个新的协同任务: " + task.getTitle());
        msg.setSourceId(task.getId());
        msg.setSourceType("collab");
        msg.setSender(task.getAssigneeName());
        messageService.createMessage(msg);

        log.info("[协同编辑] 新增任务: docName={}, taskId={}", task.getDocName(), task.getId());
        return task.getId();
    }

    /**
     * 更新任务状态
     *
     * @param taskId 任务ID
     * @param status 新状态
     * @return 是否成功
     */
    @Override
    public boolean updateTaskStatus(Long taskId, Integer status)
    {
        return taskMapper.updateStatus(taskId, status) > 0;
    }

    /**
     * 获取文档最新内容
     * 从版本记录中获取最新版本的contentText，用于加载文档时回显内容
     *
     * @param docName 文档唯一标识
     * @return 最新版本的内容文本，无版本记录则返回空字符串
     */
    @Override
    public String getLatestContent(String docName)
    {
        List<BidDocVersion> versions = versionMapper.selectByDocName(docName);
        if (versions != null && !versions.isEmpty())
        {
            // selectByDocName已按version_no DESC排序，取第一条即为最新
            return versions.get(0).getContentText() != null ? versions.get(0).getContentText() : "";
        }
        return "";
    }

    /**
     * 获取在线成员列表
     * 当前简化实现：返回空列表
     * 生产环境应通过WebSocket服务端维护在线成员状态
     *
     * @param docName 文档唯一标识
     * @return 在线成员用户名列表
     */
    @Override
    public List<String> listOnlineMembers(String docName)
    {
        // 在线成员由前端 Yjs Awareness 通过 WebSocket 实时维护，不落库、不走本接口
        // 协同编辑页已改用 CollabEditor.members-change 事件获取在线人数，本方法保留兼容
        return new ArrayList<>();
    }

    private Long generateId()
    {
        long epochBase = 1577836800L;
        long timePart  = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart  = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
