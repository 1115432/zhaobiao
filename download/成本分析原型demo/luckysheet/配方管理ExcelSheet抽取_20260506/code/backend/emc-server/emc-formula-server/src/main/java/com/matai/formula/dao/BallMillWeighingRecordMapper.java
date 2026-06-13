package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.BallMillWeighingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 球磨称重记录Mapper接口
 *
 * @author AI Assistant
 * @date 2025-01-22
 * @description 球磨称重记录数据库操作接口
 */
@Mapper
public interface BallMillWeighingRecordMapper extends BaseMapper<BallMillWeighingRecord> {

    /**
     * 根据工序任务ID查询称重记录
     * @param processTaskId 工序任务ID
     * @return 称重记录
     */
    BallMillWeighingRecord selectByProcessTaskId(@Param("processTaskId") Long processTaskId);

    /**
     * 根据球磨料编码查询称重记录列表
     * @param ballMillMaterialCode 球磨料编码
     * @return 称重记录列表
     */
    List<BallMillWeighingRecord> selectByBallMillMaterialCode(@Param("ballMillMaterialCode") String ballMillMaterialCode);

    /**
     * 根据配方单ID查询称重记录列表
     * @param formulaOrderId 配方单ID
     * @return 称重记录列表
     */
    List<BallMillWeighingRecord> selectByFormulaOrderId(@Param("formulaOrderId") Long formulaOrderId);

    /**
     * 根据时间范围查询称重记录列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 称重记录列表
     */
    List<BallMillWeighingRecord> selectByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                                   @Param("endTime") LocalDateTime endTime);

    /**
     * 根据操作员ID查询称重记录列表
     * @param operatorId 操作员ID
     * @return 称重记录列表
     */
    List<BallMillWeighingRecord> selectByOperatorId(@Param("operatorId") Long operatorId);

    /**
     * 统计指定球磨料的称重次数
     * @param ballMillMaterialCode 球磨料编码
     * @return 称重次数
     */
    Integer countByBallMillMaterialCode(@Param("ballMillMaterialCode") String ballMillMaterialCode);
}