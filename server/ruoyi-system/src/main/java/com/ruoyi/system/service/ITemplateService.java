package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidTemplate;
import com.ruoyi.system.domain.BidTemplateCategory;
import com.ruoyi.system.domain.BidTemplateCopy;

/**
 * 模板库管理服务接口
 */
public interface ITemplateService
{
    List<BidTemplate> listTemplates(BidTemplate filter, String keyword);

    BidTemplate getTemplate(Long id);

    Long createTemplate(BidTemplate template);

    void updateTemplate(Long id, BidTemplate template);

    void changeTemplateStatus(Long id, String status, Long operatorId);

    Long referenceTemplate(Long id, Long projectId, String copyName, Long operatorId);

    List<BidTemplateCategory> listCategories(String keyword);

    Long createCategory(BidTemplateCategory category);

    void updateCategory(Long id, BidTemplateCategory category);

    void deleteCategory(Long id);

    List<BidTemplateCopy> listTemplateCopies(Long templateId, Long projectId);
}
