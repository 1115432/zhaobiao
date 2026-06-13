package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.LabTestRecordBo;
import com.matai.formula.pojo.bo.LabTestRecordQueryDto;
import com.matai.formula.pojo.entity.LabTestRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface LabTestRecordMapper extends BaseMapper<LabTestRecord> {
    List<LabTestRecordBo> selectRecordPage(@Param("query") LabTestRecordQueryDto query);
    Integer selectMaxRound(@Param("sampleId") Long sampleId);
    List<LabTestRecord> selectBySampleIdAndRound(@Param("sampleId") Long sampleId, @Param("testRound") Integer testRound);
}
