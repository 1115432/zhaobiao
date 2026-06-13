package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.DelayRecordMapper;
import com.matai.formula.pojo.dto.DelayApplyDto;
import com.matai.formula.pojo.dto.DelayApproveDto;
import com.matai.formula.pojo.entity.DelayRecord;
import com.matai.formula.service.IDelayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 延期服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DelayServiceImpl implements IDelayService {

    private final DelayRecordMapper delayRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long apply(DelayApplyDto dto) {
        DelayRecord entity = new DelayRecord();
        entity.setBizType(dto.getBizType());
        entity.setBizId(dto.getBizId());
        entity.setDelayReason(dto.getDelayReason());
        entity.setApproveStatus("待审批");
        entity.setApplicantId(LoginUtil.getLoginUserId());
        entity.setCreateBy(LoginUtil.getLoginUserId());
        entity.setUpdateBy(LoginUtil.getLoginUserId());
        delayRecordMapper.insert(entity);

        log.info("创建延期申请，业务类型={}，业务ID={}", dto.getBizType(), dto.getBizId());

        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean approve(DelayApproveDto dto) {
        Long delayRecordId = dto.getDelayRecordId();
        String conclusion = dto.getConclusion();

        // 校验延期记录存在
        DelayRecord record = delayRecordMapper.selectOne(new LambdaQueryWrapper<DelayRecord>()
                .eq(DelayRecord::getId, delayRecordId), false);
        if (record == null) {
            throw new MataiException("延期记录不存在");
        }

        if (!"待审批".equals(record.getApproveStatus())) {
            throw new MataiException("延期申请已处理");
        }

        // 更新审批状态
        String newStatus = "通过".equals(conclusion) ? "通过" : "驳回";
        delayRecordMapper.update(null, new LambdaUpdateWrapper<DelayRecord>()
                .set(DelayRecord::getApproveStatus, newStatus)
                .set(DelayRecord::getApproverId, LoginUtil.getLoginUserId())
                .set(DelayRecord::getApproveTime, LocalDateTime.now())
                .set(DelayRecord::getUpdateBy, LoginUtil.getLoginUserId())
                .eq(DelayRecord::getId, delayRecordId));

        log.info("延期申请[{}]审批完成，结论：{}", delayRecordId, conclusion);

        return true;
    }
}
