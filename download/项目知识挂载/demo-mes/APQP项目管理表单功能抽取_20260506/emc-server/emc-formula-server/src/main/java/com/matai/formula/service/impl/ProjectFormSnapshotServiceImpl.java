package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yitter.idgen.YitIdHelper;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.ProjectFormSnapshotMapper;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ProjectFormSnapshot;
import com.matai.formula.service.IProjectFormSnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * APQP 表单快照服务实现
 */
@Service
@RequiredArgsConstructor
public class ProjectFormSnapshotServiceImpl implements IProjectFormSnapshotService {

    private final ProjectFormSnapshotMapper projectFormSnapshotMapper;

    @Override
    public void saveSnapshot(ProjectForm form, String formContent, String templateVersion, String snapshotType) {
        ProjectFormSnapshot snapshot = new ProjectFormSnapshot();
        snapshot.setId(YitIdHelper.nextId());
        snapshot.setProjectFormId(form.getId());
        snapshot.setRevision(form.getRevision() == null ? 1 : form.getRevision());
        snapshot.setPageKey(form.getPageKey());
        snapshot.setTemplateVersion(templateVersion);
        snapshot.setFormContent(formContent);
        snapshot.setSnapshotType(snapshotType);
        snapshot.setDeleted(0);
        snapshot.setCreateBy(LoginUtil.getLoginUserId());
        snapshot.setUpdateBy(LoginUtil.getLoginUserId());
        snapshot.setCreateTime(LocalDateTime.now());
        snapshot.setUpdateTime(LocalDateTime.now());
        projectFormSnapshotMapper.insert(snapshot);
    }

    @Override
    public ProjectFormSnapshot getLatestByRevision(Long projectFormId, Integer revision) {
        if (projectFormId == null || revision == null) {
            return null;
        }
        return projectFormSnapshotMapper.selectOne(new LambdaQueryWrapper<ProjectFormSnapshot>()
                .eq(ProjectFormSnapshot::getProjectFormId, projectFormId)
                .eq(ProjectFormSnapshot::getRevision, revision)
                .orderByDesc(ProjectFormSnapshot::getCreateTime)
                .last("limit 1"), false);
    }

    @Override
    public ProjectFormSnapshot getLatest(Long projectFormId) {
        if (projectFormId == null) {
            return null;
        }
        return projectFormSnapshotMapper.selectOne(new LambdaQueryWrapper<ProjectFormSnapshot>()
                .eq(ProjectFormSnapshot::getProjectFormId, projectFormId)
                .orderByDesc(ProjectFormSnapshot::getRevision)
                .orderByDesc(ProjectFormSnapshot::getCreateTime)
                .last("limit 1"), false);
    }
}
