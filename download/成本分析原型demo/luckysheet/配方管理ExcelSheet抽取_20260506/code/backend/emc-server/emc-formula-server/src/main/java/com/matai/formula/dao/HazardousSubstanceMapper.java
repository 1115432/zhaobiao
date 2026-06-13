package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.HazardousSubstanceQuery;
import com.matai.formula.pojo.entity.HazardousSubstance;
import com.matai.formula.pojo.vo.HazardousSubstanceVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HazardousSubstanceMapper extends BaseMapper<HazardousSubstance> {

    List<HazardousSubstanceVo> selectPageWithCustomer(@Param("query") HazardousSubstanceQuery query);

    int logicDeleteByCustomerIds(@Param("customerIds") List<Long> customerIds, @Param("updateBy") Long updateBy);
}
