package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidTemplate;
import com.ruoyi.system.domain.BidTemplateCategory;
import com.ruoyi.system.domain.BidTemplateCopy;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.BidTemplateCategoryMapper;
import com.ruoyi.system.mapper.BidTemplateCopyMapper;
import com.ruoyi.system.mapper.BidTemplateMapper;
import com.ruoyi.system.service.ITemplateService;

/**
 * 模板库管理服务实现
 */
@Service
public class TemplateServiceImpl implements ITemplateService
{
    @Autowired
    private BidTemplateMapper templateMapper;

    @Autowired
    private BidTemplateCategoryMapper categoryMapper;

    @Autowired
    private BidTemplateCopyMapper copyMapper;

    @Autowired
    private BidProjectMapper projectMapper;

    @Override
    public List<BidTemplate> listTemplates(BidTemplate filter, String keyword)
    {
        return templateMapper.selectTemplateList(filter, keyword);
    }

    @Override
    public BidTemplate getTemplate(Long id)
    {
        BidTemplate template = templateMapper.selectTemplateById(id);
        if (template == null)
        {
            throw new ServiceException("模板不存在或已删除");
        }
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplate(BidTemplate template)
    {
        if (template == null)
        {
            throw new ServiceException("模板信息不能为空");
        }
        int conflict = templateMapper.countByTemplateName(template.getTemplateName(), null);
        if (conflict > 0)
        {
            throw new ServiceException("模板名称已存在");
        }
        BidTemplateCategory category = categoryMapper.selectCategoryById(template.getCategoryId());
        if (category == null)
        {
            throw new ServiceException("模板分类不存在");
        }
        Long id = generateId();
        template.setId(id);
        if (template.getStatus() == null)
        {
            template.setStatus("ENABLED");
        }
        if (template.getRefCount() == null)
        {
            template.setRefCount(0);
        }
        if (template.getVersion() == null)
        {
            template.setVersion(1);
        }
        Date now = new Date();
        template.setCreateTime(now);
        template.setUpdateTime(now);
        templateMapper.insertTemplate(template);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(Long id, BidTemplate template)
    {
        BidTemplate existing = templateMapper.selectTemplateById(id);
        if (existing == null)
        {
            throw new ServiceException("模板不存在或已删除");
        }
        int conflict = templateMapper.countByTemplateName(template.getTemplateName(), id);
        if (conflict > 0)
        {
            throw new ServiceException("模板名称已存在");
        }
        template.setId(id);
        template.setUpdateTime(new Date());
        templateMapper.updateTemplate(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeTemplateStatus(Long id, String status, Long operatorId)
    {
        BidTemplate template = templateMapper.selectTemplateById(id);
        if (template == null)
        {
            throw new ServiceException("模板不存在或已删除");
        }
        if (template.getStatus().equals(status))
        {
            return;
        }
        templateMapper.updateTemplateStatus(id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long referenceTemplate(Long id, Long projectId, String copyName, Long operatorId)
    {
        BidTemplate template = templateMapper.selectTemplateById(id);
        if (template == null)
        {
            throw new ServiceException("模板不存在或已删除");
        }
        BidProject project = projectMapper.selectBidProjectById(projectId);
        if (project == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }
        Long copyId = generateId();
        BidTemplateCopy copy = new BidTemplateCopy();
        copy.setId(copyId);
        copy.setTemplateId(id);
        copy.setProjectId(projectId);
        copy.setCopyName(copyName);
        copy.setFileUrl(template.getFileUrl());
        copy.setFileName(template.getFileName());
        copy.setCreateBy(operatorId);
        copy.setCreateTime(new Date());
        copyMapper.insertTemplateCopy(copy);
        templateMapper.updateTemplateRefCount(id, 1);
        return copyId;
    }

    @Override
    public List<BidTemplateCategory> listCategories(String keyword)
    {
        return categoryMapper.selectCategoryList(keyword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCategory(BidTemplateCategory category)
    {
        if (category == null)
        {
            throw new ServiceException("分类信息不能为空");
        }
        int conflict = categoryMapper.countByCategoryName(category.getCategoryName(), null);
        if (conflict > 0)
        {
            throw new ServiceException("分类名称已存在");
        }
        Long id = generateId();
        category.setId(id);
        Date now = new Date();
        category.setCreateTime(now);
        category.setUpdateTime(now);
        categoryMapper.insertCategory(category);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(Long id, BidTemplateCategory category)
    {
        BidTemplateCategory existing = categoryMapper.selectCategoryById(id);
        if (existing == null)
        {
            throw new ServiceException("模板分类不存在或已删除");
        }
        int conflict = categoryMapper.countByCategoryName(category.getCategoryName(), id);
        if (conflict > 0)
        {
            throw new ServiceException("分类名称已存在");
        }
        category.setId(id);
        category.setUpdateTime(new Date());
        categoryMapper.updateCategory(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id)
    {
        BidTemplateCategory existing = categoryMapper.selectCategoryById(id);
        if (existing == null)
        {
            throw new ServiceException("模板分类不存在或已删除");
        }
        int templateCount = templateMapper.countByCategory(id);
        if (templateCount > 0)
        {
            throw new ServiceException("分类下仍有关联模板，无法删除");
        }
        categoryMapper.deleteCategory(id);
    }

    @Override
    public List<BidTemplateCopy> listTemplateCopies(Long templateId, Long projectId)
    {
        return copyMapper.selectCopyList(templateId, projectId);
    }

    private Long generateId()
    {
        long epochBase = 1577836800L;
        long timePart = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
