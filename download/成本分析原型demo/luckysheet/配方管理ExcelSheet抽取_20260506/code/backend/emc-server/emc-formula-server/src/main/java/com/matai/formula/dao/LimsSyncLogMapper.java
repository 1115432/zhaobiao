package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.SyncLogBo;
import com.matai.formula.pojo.bo.SyncLogQueryDto;
import com.matai.formula.pojo.entity.LimsSyncLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface LimsSyncLogMapper extends BaseMapper<LimsSyncLog> {
    List<SyncLogBo> selectLogPage(@Param("query") SyncLogQueryDto query);
}
