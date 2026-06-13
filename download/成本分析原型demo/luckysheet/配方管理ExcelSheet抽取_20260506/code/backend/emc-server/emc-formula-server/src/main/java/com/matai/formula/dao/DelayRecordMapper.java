package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.DelayRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 延期记录数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface DelayRecordMapper extends BaseMapper<DelayRecord> {

    /**
     * 根据业务类型和业务ID查询延期记录列表
     *
     * @param bizType 业务类型
     * @param bizId   业务ID
     * @return 延期记录列表
     */
    List<DelayRecord> listByBiz(@Param("bizType") String bizType, @Param("bizId") Long bizId);
}
