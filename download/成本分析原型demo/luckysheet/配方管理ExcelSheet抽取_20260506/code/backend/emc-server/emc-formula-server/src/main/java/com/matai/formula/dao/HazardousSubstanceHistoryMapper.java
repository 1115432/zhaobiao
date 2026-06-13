package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.HazardousSubstanceHistory;
import com.matai.formula.pojo.vo.HazardousSubstanceHistoryVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HazardousSubstanceHistoryMapper extends BaseMapper<HazardousSubstanceHistory> {

    List<HazardousSubstanceHistoryVo> selectHistoryBySubstanceId(@Param("substanceId") Long substanceId);

    void logicDeleteByCustomerIds(@Param("customerIds") List<Long> customerIds, @Param("updateBy") Long updateBy);
}