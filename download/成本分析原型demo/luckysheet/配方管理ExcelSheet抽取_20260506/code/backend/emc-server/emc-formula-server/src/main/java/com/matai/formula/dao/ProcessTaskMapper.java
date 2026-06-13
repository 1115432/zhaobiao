package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.matai.formula.pojo.dto.ProcessTaskListQueryDto;
import com.matai.formula.pojo.dto.ProcessTaskOrderDto;
import com.matai.formula.pojo.entity.ProcessTask;
import com.matai.formula.pojo.vo.ExecutableProcessTaskListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 *
 * @author HuYiBao
 * @date 2025-09-24
 */
@Mapper
public interface ProcessTaskMapper extends BaseMapper<ProcessTask> {

    List<ProcessTaskOrderDto> getNotCompletedProcessTaskOrder();

    /**
     * 分页查询生产任务列表
     *
     * @param page 分页对象
     * @param queryDto 查询条件
     * @return 分页结果
     */
    IPage<ExecutableProcessTaskListVo> selectProcessTaskPage(
            IPage<ExecutableProcessTaskListVo> page,
            @Param("queryDto") ProcessTaskListQueryDto queryDto
    );

}