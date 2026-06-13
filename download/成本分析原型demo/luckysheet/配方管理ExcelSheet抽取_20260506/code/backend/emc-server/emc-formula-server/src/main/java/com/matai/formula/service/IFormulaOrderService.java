package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.bo.FormulaOrderBo;
import com.matai.formula.pojo.bo.FormulaOrderQuery;
import com.matai.formula.pojo.entity.FormulaOrder;
import com.matai.formula.pojo.vo.FormulaOrderBatchRefVo;
import com.matai.formula.pojo.vo.FormulaOrderDetailVo;
import com.matai.formula.pojo.vo.FormulaOrderListVo;

import java.util.List;

/**
 * 配方检查下单服务接口
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
public interface IFormulaOrderService extends IService<FormulaOrder> {

    /**
     * 分页查询配方检查下单列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    List<FormulaOrderListVo> listFormulaOrder(FormulaOrderQuery query);

    /**
     * 按配方ID查询该配方下全部生产记录（不按createBy过滤）
     *
     * @param formulaId 配方ID
     * @return 生产记录列表
     */
    List<FormulaOrderListVo> listByFormulaId(Long formulaId);

    /**
     * 根据ID查询配方检查下单详情
     *
     * @param id 主键ID
     * @return 详情信息
     */
    FormulaOrderDetailVo getFormulaOrder(Long id);

    /**
     * 根据ID查询配方检查下单详情（不按createBy过滤）
     *
     * @param id 主键ID
     * @return 详情信息
     */
    FormulaOrderDetailVo getFormulaOrderById(Long id);

    /**
     * 创建配方检查下单
     *
     * @param formulaOrderBo 配方检查下单信息
     * @return 主键ID
     */
    Long createFormulaOrder(FormulaOrderBo formulaOrderBo);

    /**
     * 更新配方检查下单
     *
     * @param formulaOrderBo 配方检查下单信息
     * @return 是否成功
     */
    Boolean updateFormulaOrder(FormulaOrderBo formulaOrderBo);

    /**
     * 删除配方检查下单
     *
     * @param id 主键ID
     * @return 是否成功
     */
    Boolean deleteFormulaOrder(Long id);

    /**
     * 根据配方ID查询最近一次下单记录
     *
     * @param formulaId 配方ID
     * @return 最近一次下单详情，若无则返回null
     */
    FormulaOrderDetailVo getLatestFormulaOrder(Long formulaId);

    /**
     * 按产线查询可供参考的历史批号（已进入生产/完成/归档）
     */
    List<FormulaOrderBatchRefVo> listReferenceBatchNosByProductionLine(String productionLine);

    /**
     * 按批号 + 产线查询下单详情（用于根据参考批号回填工艺参数，不按创建人过滤）
     */
    FormulaOrderDetailVo getFormulaOrderByBatchNoAndProductionLine(String batchNo, String productionLine);
}