package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ProcessScanLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工序单扫描记录Mapper接口
 *
 * @author Matai
 * @date 2026-02-26
 */
@Mapper
public interface ProcessScanLogMapper extends BaseMapper<ProcessScanLog> {
}
