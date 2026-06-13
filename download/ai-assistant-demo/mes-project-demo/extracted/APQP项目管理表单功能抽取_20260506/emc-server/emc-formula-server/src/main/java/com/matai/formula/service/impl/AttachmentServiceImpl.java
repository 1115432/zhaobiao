package com.matai.formula.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.matai.core.util.CollectionUtil;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.AttachmentMapper;
import com.matai.formula.pojo.bo.AttachmentQuery;
import com.matai.formula.pojo.dto.AttachmentBindDto;
import com.matai.formula.pojo.entity.Attachment;
import com.matai.formula.pojo.vo.AttachmentListVo;
import com.matai.formula.service.IAttachmentService;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 附件关联服务实现类
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements IAttachmentService {

    private final AttachmentMapper attachmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long bind(AttachmentBindDto dto) {
        Attachment entity = new Attachment();
        entity.setBizType(dto.getBizType());
        entity.setBizId(dto.getBizId());
        entity.setFileUuid(dto.getFileUuid());
        entity.setFileName(dto.getFileName());
        entity.setFileSize(dto.getFileSize());
        entity.setFileType(dto.getFileType());
        entity.setUploaderId(LoginUtil.getLoginUserId());
        entity.setCreateBy(LoginUtil.getLoginUserId());
        entity.setUpdateBy(LoginUtil.getLoginUserId());
        attachmentMapper.insert(entity);

        return entity.getId();
    }

    @Override
    public List<AttachmentListVo> list(AttachmentQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<AttachmentListVo> voList = attachmentMapper.listByQuery(query);
        if (CollectionUtil.isEmpty(voList)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String delete(Long id) {
        if (id == null) {
            return "not_found";
        }

        Attachment existing = attachmentMapper.selectOne(new LambdaQueryWrapper<Attachment>()
                .eq(Attachment::getId, id), false);
        if (existing == null) {
            return "not_found";
        }

        attachmentMapper.deleteById(id);

        return "ok";
    }
}
