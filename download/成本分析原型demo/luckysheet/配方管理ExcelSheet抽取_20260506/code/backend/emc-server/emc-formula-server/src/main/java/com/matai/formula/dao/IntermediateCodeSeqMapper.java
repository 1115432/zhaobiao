package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.IntermediateCodeSeq;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 中间体原料代码序号（行锁递增）
 */
@Mapper
public interface IntermediateCodeSeqMapper extends BaseMapper<IntermediateCodeSeq> {

    @Select("SELECT next_seq FROM emc_intermediate_code_seq WHERE id = #{id} FOR UPDATE")
    Long lockAndGetNextSeq(@Param("id") Long id);

    @Update("UPDATE emc_intermediate_code_seq SET next_seq = next_seq + 1 WHERE id = #{id}")
    int incrementSeq(@Param("id") Long id);
}
