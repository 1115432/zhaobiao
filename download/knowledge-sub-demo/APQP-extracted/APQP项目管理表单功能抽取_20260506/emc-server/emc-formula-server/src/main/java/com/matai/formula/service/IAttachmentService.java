package com.matai.formula.service;

import com.matai.formula.pojo.bo.AttachmentQuery;
import com.matai.formula.pojo.dto.AttachmentBindDto;
import com.matai.formula.pojo.vo.AttachmentListVo;

import java.util.List;

/**
 * 附件关联服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IAttachmentService {

    /**
     * 绑定附件
     *
     * @param dto 绑定参数
     * @return 附件关联ID
     */
    Long bind(AttachmentBindDto dto);

    /**
     * 查询附件关联列表
     *
     * @param query 查询条件
     * @return 附件关联列表
     */
    List<AttachmentListVo> list(AttachmentQuery query);

    /**
     * 删除附件关联
     *
     * @param id 附件关联ID
     * @return 删除结果（ok/not_found）
     */
    String delete(Long id);
}
