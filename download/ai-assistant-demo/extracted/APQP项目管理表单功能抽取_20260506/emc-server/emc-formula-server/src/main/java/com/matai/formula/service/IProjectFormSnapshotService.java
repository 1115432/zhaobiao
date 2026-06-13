package com.matai.formula.service;

import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.entity.ProjectFormSnapshot;

/**
 * APQP 表单快照服务
 */
public interface IProjectFormSnapshotService {

    void saveSnapshot(ProjectForm form, String formContent, String templateVersion, String snapshotType);

    ProjectFormSnapshot getLatestByRevision(Long projectFormId, Integer revision);

    ProjectFormSnapshot getLatest(Long projectFormId);
}
