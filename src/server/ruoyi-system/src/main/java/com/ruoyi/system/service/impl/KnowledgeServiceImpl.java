package com.ruoyi.system.service.impl;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidCompetitor;
import com.ruoyi.system.domain.BidCompetitorBidRecord;
import com.ruoyi.system.domain.BidKnowledgeItem;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.mapper.BidCompetitorBidRecordMapper;
import com.ruoyi.system.mapper.BidCompetitorMapper;
import com.ruoyi.system.mapper.BidKnowledgeItemMapper;
import com.ruoyi.system.domain.vo.SearchResultVO;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.service.IKnowledgeService;
import com.ruoyi.system.service.IRagKnowledgeService;

/**
 * 知识库管理服务实现
 * 负责知识条目、竞争对手档案、项目归档快照等核心业务
 */
@Service
public class KnowledgeServiceImpl implements IKnowledgeService
{
    private static final String DEFAULT_ITEM_STATUS = "IN_REVIEW";

    @Autowired
    private BidKnowledgeItemMapper knowledgeItemMapper;

    @Autowired
    private BidCompetitorMapper competitorMapper;

    @Autowired
    private BidCompetitorBidRecordMapper competitorBidRecordMapper;

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private IRagKnowledgeService ragKnowledgeService;

    @Override
    public List<BidKnowledgeItem> listKnowledgeItems(BidKnowledgeItem filter, String keyword, Date startTime, Date endTime)
    {
        return knowledgeItemMapper.selectKnowledgeItemList(filter, keyword, startTime, endTime);
    }

    @Override
    public BidKnowledgeItem getKnowledgeItem(Long id)
    {
        BidKnowledgeItem item = knowledgeItemMapper.selectKnowledgeItemById(id);
        if (item == null)
        {
            throw new ServiceException("知识条目不存在或已删除");
        }
        return item;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createKnowledgeItem(BidKnowledgeItem item)
    {
        if (item == null)
        {
            throw new ServiceException("知识条目信息不能为空");
        }
        Long id = generateId();
        item.setId(id);
        if (item.getStatus() == null)
        {
            item.setStatus(DEFAULT_ITEM_STATUS);
        }
        if (item.getRefCount() == null)
        {
            item.setRefCount(0);
        }
        Date now = new Date();
        if (item.getCreateTime() == null)
        {
            item.setCreateTime(now);
        }
        if (item.getUpdateTime() == null)
        {
            item.setUpdateTime(now);
        }
        if (item.getUpdateBy() == null)
        {
            item.setUpdateBy(item.getCreateBy());
        }
        knowledgeItemMapper.insertKnowledgeItem(item);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateKnowledgeItem(Long id, BidKnowledgeItem item)
    {
        if (id == null)
        {
            throw new ServiceException("知识条目ID不能为空");
        }
        BidKnowledgeItem existing = knowledgeItemMapper.selectKnowledgeItemById(id);
        if (existing == null)
        {
            throw new ServiceException("知识条目不存在或已删除");
        }
        item.setId(id);
        item.setUpdateTime(new Date());
        knowledgeItemMapper.updateKnowledgeItem(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteKnowledgeItem(Long id)
    {
        if (id == null)
        {
            return;
        }
        int rows = knowledgeItemMapper.deleteKnowledgeItemById(id);
        if (rows == 0)
        {
            throw new ServiceException("知识条目不存在或已删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int referenceKnowledgeItem(Long id, Long projectId, String referenceScene)
    {
        BidKnowledgeItem item = knowledgeItemMapper.selectKnowledgeItemById(id);
        if (item == null)
        {
            throw new ServiceException("知识条目不存在或已删除");
        }
        knowledgeItemMapper.updateKnowledgeItemRefCount(id, 1);
        BidKnowledgeItem refreshed = knowledgeItemMapper.selectKnowledgeItemById(id);
        return refreshed != null && refreshed.getRefCount() != null ? refreshed.getRefCount() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createArchiveSnapshot(Long projectId, Long operatorId)
    {
        if (projectId == null)
        {
            throw new ServiceException("项目ID不能为空");
        }
        BidKnowledgeItem existed = knowledgeItemMapper.selectArchiveBySource(projectId);
        if (existed != null)
        {
            return existed.getId();
        }
        BidProject project = projectMapper.selectBidProjectById(projectId);
        if (project == null)
        {
            throw new ServiceException("项目不存在或已删除");
        }
        Date now = new Date();
        BidKnowledgeItem snapshot = new BidKnowledgeItem();
        snapshot.setId(generateId());
        snapshot.setItemType("ARCHIVE");
        snapshot.setTitle(project.getProjectName());
        snapshot.setIndustry(project.getProjectType());
        snapshot.setProjectId(projectId);
        snapshot.setStatus("APPROVED");
        snapshot.setHighlight("项目归档自动生成");
        snapshot.setRefCount(0);
        snapshot.setSourceId(projectId);
        snapshot.setCreateBy(operatorId);
        snapshot.setCreateTime(now);
        snapshot.setUpdateBy(operatorId);
        snapshot.setUpdateTime(now);
        knowledgeItemMapper.insertKnowledgeItem(snapshot);
        return snapshot.getId();
    }

    @Override
    public List<BidKnowledgeItem> searchKnowledge(String keyword, String itemType, int limit)
    {
        if (limit <= 0)
        {
            return Collections.emptyList();
        }
        return knowledgeItemMapper.selectTopByKeyword(keyword, itemType, limit);
    }

    @Override
    public List<SearchResultVO> semanticSearch(String keyword, Long projectId, int limit)
    {
        if (keyword == null || keyword.trim().isEmpty())
        {
            return Collections.emptyList();
        }
        if (projectId == null)
        {
            throw new ServiceException("项目ID不能为空");
        }
        int effectiveLimit = limit > 0 ? limit : 20;
        return ragKnowledgeService.searchByProjectMount(projectId, keyword.trim(), effectiveLimit);
    }

    @Override
    public List<BidCompetitor> listCompetitors(String keyword, String industry)
    {
        List<BidCompetitor> list = competitorMapper.selectCompetitorList(keyword, industry);
        if (list == null || list.isEmpty())
        {
            return list;
        }
        List<Long> ids = list.stream().map(BidCompetitor::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (ids.isEmpty())
        {
            return list;
        }
        List<Map<String, Object>> statsList = competitorMapper.selectCompetitorStats(ids);
        if (statsList == null)
        {
            statsList = Collections.emptyList();
        }
        Map<Long, Map<String, Object>> statsMap = new HashMap<>(statsList.size());
        for (Map<String, Object> row : statsList)
        {
            Long competitorId = row.get("competitorId") != null ? ((Number) row.get("competitorId")).longValue() : null;
            if (competitorId != null)
            {
                statsMap.put(competitorId, row);
            }
        }
        for (BidCompetitor competitor : list)
        {
            Map<String, Object> stat = statsMap.get(competitor.getId());
            if (stat != null)
            {
                competitor.setTotalBidTimes(stat.get("totalTimes") == null ? 0 : ((Number) stat.get("totalTimes")).intValue());
                competitor.setTotalWinTimes(stat.get("winTimes") == null ? 0 : ((Number) stat.get("winTimes")).intValue());
            }
            else
            {
                competitor.setTotalBidTimes(0);
                competitor.setTotalWinTimes(0);
            }
        }
        return list;
    }

    @Override
    public BidCompetitor getCompetitor(Long id)
    {
        BidCompetitor competitor = competitorMapper.selectCompetitorById(id);
        if (competitor == null)
        {
            throw new ServiceException("竞争对手不存在或已删除");
        }
        List<Map<String, Object>> statList = competitorMapper.selectCompetitorStats(Collections.singletonList(id));
        if (statList != null && !statList.isEmpty())
        {
            Map<String, Object> stat = statList.get(0);
            competitor.setTotalBidTimes(stat.get("totalTimes") == null ? 0 : ((Number) stat.get("totalTimes")).intValue());
            competitor.setTotalWinTimes(stat.get("winTimes") == null ? 0 : ((Number) stat.get("winTimes")).intValue());
        }
        else
        {
            competitor.setTotalBidTimes(0);
            competitor.setTotalWinTimes(0);
        }
        List<BidCompetitorBidRecord> records = competitorBidRecordMapper.selectRecentRecords(id, 10);
        competitor.setRecentBidRecords(records);
        return competitor;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCompetitor(BidCompetitor competitor)
    {
        if (competitor == null)
        {
            throw new ServiceException("竞争对手信息不能为空");
        }
        int conflict = competitorMapper.countByCompanyName(competitor.getCompanyName(), null);
        if (conflict > 0)
        {
            throw new ServiceException("企业名称已存在");
        }
        Long id = generateId();
        competitor.setId(id);
        Date now = new Date();
        competitor.setCreateTime(now);
        competitor.setUpdateTime(now);
        competitorMapper.insertCompetitor(competitor);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompetitor(Long id, BidCompetitor competitor)
    {
        if (id == null)
        {
            throw new ServiceException("竞争对手ID不能为空");
        }
        BidCompetitor existing = competitorMapper.selectCompetitorById(id);
        if (existing == null)
        {
            throw new ServiceException("竞争对手不存在或已删除");
        }
        int conflict = competitorMapper.countByCompanyName(competitor.getCompanyName(), id);
        if (conflict > 0)
        {
            throw new ServiceException("企业名称已存在");
        }
        competitor.setId(id);
        competitor.setUpdateTime(new Date());
        competitorMapper.updateCompetitor(competitor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCompetitor(Long id)
    {
        if (id == null)
        {
            return;
        }
        int rows = competitorMapper.deleteCompetitorById(id);
        if (rows == 0)
        {
            throw new ServiceException("竞争对手不存在或已删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCompetitorRecord(Long competitorId, BidCompetitorBidRecord record)
    {
        if (competitorId == null)
        {
            throw new ServiceException("竞争对手ID不能为空");
        }
        BidCompetitor competitor = competitorMapper.selectCompetitorById(competitorId);
        if (competitor == null)
        {
            throw new ServiceException("竞争对手不存在或已删除");
        }
        Long recordId = generateId();
        record.setId(recordId);
        record.setCompetitorId(competitorId);
        if (record.getCreateTime() == null)
        {
            record.setCreateTime(new Date());
        }
        competitorBidRecordMapper.insertRecord(record);
        return recordId;
    }

    @Override
    public List<BidCompetitorBidRecord> listCompetitorRecords(Long competitorId)
    {
        return competitorBidRecordMapper.selectRecordList(competitorId);
    }

    // ============================================================
    // 私有方法
    // ============================================================

    private Long generateId()
    {
        long epochBase = 1577836800L; // 2020-01-01 00:00:00 UTC
        long timePart = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
