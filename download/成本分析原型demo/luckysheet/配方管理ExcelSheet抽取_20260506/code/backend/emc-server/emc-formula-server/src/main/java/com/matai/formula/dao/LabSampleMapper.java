package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.LabSampleBo;
import com.matai.formula.pojo.bo.LabSampleQueryDto;
import com.matai.formula.pojo.entity.LabSample;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface LabSampleMapper extends BaseMapper<LabSample> {
    List<LabSampleBo> selectSamplePage(@Param("query") LabSampleQueryDto query);
    Integer selectMaxSampleSeq(@Param("yearPrefix") String yearPrefix);
}
