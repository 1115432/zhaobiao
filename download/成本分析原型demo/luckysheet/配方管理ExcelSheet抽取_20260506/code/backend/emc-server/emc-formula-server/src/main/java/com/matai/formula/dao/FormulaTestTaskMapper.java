package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.TestTaskBo;
import com.matai.formula.pojo.bo.TestTaskQuery;
import com.matai.formula.pojo.entity.FormulaTestTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 配方测试任务Mapper
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Mapper
public interface FormulaTestTaskMapper extends BaseMapper<FormulaTestTask> {

    /**
     * 分页查询测试任务列表
     *
     * @param query 查询条件
     * @return 测试任务列表
     */
    List<TestTaskBo> selectTestTaskPage(@Param("query") TestTaskQuery query);

    /**
     * 根据ID查询测试任务详情
     *
     * @param id 测试任务ID
     * @return 测试任务详情
     */
    TestTaskBo selectTestTaskById(@Param("id") Long id);

    /**
     * 根据配方订单ID查询测试任务
     *
     * @param formulaOrderId 配方订单ID
     * @return 测试任务
     */
    FormulaTestTask selectByFormulaOrderId(@Param("formulaOrderId") Long formulaOrderId);

    /**
     * 根据工序任务ID查询测试任务
     *
     * @param processTaskId 工序任务ID
     * @return 测试任务
     */
    FormulaTestTask selectByProcessTaskId(@Param("processTaskId") Long processTaskId);
}
