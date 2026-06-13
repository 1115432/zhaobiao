package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.AttachmentQuery;
import com.matai.formula.pojo.entity.Attachment;
import com.matai.formula.pojo.vo.AttachmentListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 附件关联记录数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface AttachmentMapper extends BaseMapper<Attachment> {

    /**
     * 根据业务类型和业务ID查询附件关联列表
     *
     * @param query 查询条件
     * @return 附件关联列表
     */
    List<AttachmentListVo> listByQuery(@Param("query") AttachmentQuery query);

    /**
     * 根据业务类型和业务ID查询附件关联列表
     *
     * @param bizType 业务类型
     * @param bizId   业务ID
     * @return 附件关联列表
     */
    List<AttachmentListVo> listByBiz(@Param("bizType") String bizType, @Param("bizId") Long bizId);
}
