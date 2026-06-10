package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.ProjectKnowledgeBaseMount;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.vo.MountVO;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.ProjectKnowledgeBaseMountMapper;
import com.ruoyi.system.mapper.RagKnowledgeBaseMapper;
import com.ruoyi.system.service.IProjectMountService;

/**
 * 项目知识库挂载服务实现
 */
@Service
public class ProjectMountServiceImpl implements IProjectMountService
{
    private static final int MAX_MOUNT_COUNT = 3;
    private static final String ATTR_GLOBAL = "global";
    private static final String ATTR_PROJECT = "project";

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private ProjectKnowledgeBaseMountMapper mountMapper;

    @Autowired
    private RagKnowledgeBaseMapper kbMapper;

    @Override
    public List<MountVO> listMounted(Long projectId)
    {
        requireProject(projectId);
        return mountMapper.selectMountedByProjectId(projectId);
    }

    @Override
    public List<RagKnowledgeBase> listAvailable(Long projectId, Long userId)
    {
        requireProject(projectId);
        return kbMapper.selectMountableList(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long mount(Long projectId, Long kbId, Long userId)
    {
        requireProject(projectId);
        if (kbId == null)
        {
            throw new ServiceException("kbId 不能为空");
        }
        if (mountMapper.countByProjectId(projectId) >= MAX_MOUNT_COUNT)
        {
            throw new ServiceException("已达到最大挂载数量（3个）");
        }
        RagKnowledgeBase kb = kbMapper.selectById(kbId);
        if (kb == null)
        {
            throw new ServiceException("知识库不存在");
        }
        String attr = kb.getAttr();
        if (attr == null || (!ATTR_GLOBAL.equals(attr) && !ATTR_PROJECT.equals(attr)))
        {
            throw new ServiceException("个人知识库不可挂载");
        }
        if (mountMapper.countByProjectAndKb(projectId, kbId) > 0)
        {
            throw new ServiceException("已挂载该知识库");
        }
        Long id = generateId();
        ProjectKnowledgeBaseMount mount = new ProjectKnowledgeBaseMount();
        mount.setId(id);
        mount.setProjectId(projectId);
        mount.setKbId(kbId);
        mount.setMountUser(userId);
        mount.setMountTime(new Date());
        mountMapper.insert(mount);
        kb.setMountCount(kb.getMountCount() != null ? kb.getMountCount() + 1 : 1);
        kbMapper.update(kb);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unmount(Long mountId)
    {
        ProjectKnowledgeBaseMount mount = mountMapper.selectById(mountId);
        if (mount == null)
        {
            throw new ServiceException("挂载记录不存在");
        }
        doUnmount(mount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unmountByProjectAndKb(Long projectId, Long kbId)
    {
        requireProject(projectId);
        ProjectKnowledgeBaseMount mount = mountMapper.selectByProjectAndKb(projectId, kbId);
        if (mount == null)
        {
            throw new ServiceException("挂载关系不存在");
        }
        doUnmount(mount);
    }

    /**
     * 执行卸载并递减知识库挂载次数
     */
    private void doUnmount(ProjectKnowledgeBaseMount mount)
    {
        mountMapper.softDelete(mount.getId());
        RagKnowledgeBase kb = kbMapper.selectById(mount.getKbId());
        if (kb != null && kb.getMountCount() != null && kb.getMountCount() > 0)
        {
            kb.setMountCount(kb.getMountCount() - 1);
            kbMapper.update(kb);
        }
    }

    private void requireProject(Long projectId)
    {
        if (projectId == null)
        {
            throw new ServiceException("项目ID不能为空");
        }
        BidProject project = projectMapper.selectBidProjectById(projectId);
        if (project == null)
        {
            throw new ServiceException("项目不存在");
        }
    }

    private Long generateId()
    {
        long epochBase = 1577836800L;
        long timePart = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
