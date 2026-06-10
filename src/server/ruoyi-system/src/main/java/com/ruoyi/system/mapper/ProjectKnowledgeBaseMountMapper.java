package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.ProjectKnowledgeBaseMount;
import com.ruoyi.system.domain.vo.MountVO;

/**
 * 项目知识库挂载 Mapper
 */
public interface ProjectKnowledgeBaseMountMapper
{
    ProjectKnowledgeBaseMount selectById(@Param("id") Long id);

    List<MountVO> selectMountedByProjectId(@Param("projectId") Long projectId);

    List<Long> selectKbIdsByProjectId(@Param("projectId") Long projectId);

    int countByProjectId(@Param("projectId") Long projectId);

    int countByProjectAndKb(@Param("projectId") Long projectId, @Param("kbId") Long kbId);

    int countByKbId(@Param("kbId") Long kbId);

    int insert(ProjectKnowledgeBaseMount mount);

    int softDelete(@Param("id") Long id);

    ProjectKnowledgeBaseMount selectByProjectAndKb(@Param("projectId") Long projectId, @Param("kbId") Long kbId);

    int softDeleteByProjectAndKb(@Param("projectId") Long projectId, @Param("kbId") Long kbId);
}
