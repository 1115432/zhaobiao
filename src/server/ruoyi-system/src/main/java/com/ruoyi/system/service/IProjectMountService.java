package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.vo.MountVO;

/**
 * 项目知识库挂载服务
 */
public interface IProjectMountService
{
    List<MountVO> listMounted(Long projectId);

    List<RagKnowledgeBase> listAvailable(Long projectId, Long userId);

    Long mount(Long projectId, Long kbId, Long userId);

    void unmount(Long mountId);

    void unmountByProjectAndKb(Long projectId, Long kbId);
}
