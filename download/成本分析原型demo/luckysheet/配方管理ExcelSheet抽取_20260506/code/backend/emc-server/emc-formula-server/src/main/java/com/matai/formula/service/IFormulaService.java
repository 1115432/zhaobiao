package com.matai.formula.service;

import com.matai.formula.pojo.bo.FormulaBo;
import com.matai.formula.pojo.bo.FormulaQuery;
import com.matai.formula.pojo.dto.CreateBallMillCodeDto;
import com.matai.formula.pojo.vo.*;

import java.util.Collection;
import java.util.List;

/**
 * 配方基础信息服务接口
 *
 * @author claude
 * @date 2025-08-04
 */
public interface IFormulaService {


    /**
     * 根据查询条件查询配方列表
     *
     * @param query 查询参数
     * @return 配方列表
     */
    List<FormulaListVo> listFormula(FormulaQuery query);

    /**
     * 根据ID查询配方详情
     *
     * @param id 主键
     * @return 配方详情
     */
    FormulaDetailVo getFormula(Long id);


    /**
     * 根据配方ID查询关联的原料列表
     *
     * @param formulaId 配方ID
     * @return 原料列表
     */
    public List<MaterialListVo> listMaterialByFormulaId(Long formulaId);

    /**
     * 创建配方
     *
     * @param bo 创建配方参数
     * @return 创建结果
     */
    Long addFormula(FormulaBo bo);

    /**
     * 更新配方
     *
     * @param bo 更新配方参数
     */
    void updateFormula(FormulaBo bo);

    /**
     * 删除配方
     *
     * @param ids 主键列表
     */
    void deleteFormula(Collection<Long> ids);

    /**
     * 查询粒度数据
     *
     * @param ids
     * @return
     */
    List<FormulaPsdVo> listPsd(Collection<Long> ids);

    /**
     * 根据B/H规则获取合并后的原料明细
     *
     * @param formulaId 配方ID
     * @return 合并后的原料明细
     */
    MergedMaterialDetailVo getMergeMaterialByBhRule(Long formulaId);

    /**
     * 根据B/H规则获取合并后的原料明细
     *
     * @param
     * @return 合并后的原料明细
     */
    MergedMaterialDetailVo mergeMaterialByBhRule(CreateBallMillCodeDto dto);

    /**
     * 发布配方
     *
     * @param id 配方ID
     */
    void publishFormula(Long id);

    /**
     * 撤回配方
     *
     * @param id 配方ID
     */
    void withdrawFormula(Long id);

    /**
     * 获取当前登录用户创建的配方（按配方型号分组）
     *
     * @return 当前用户创建的配方型号列表
     */
    List<FormulaModelVo> getCurrentUserFormulas();

    /**
     * 获取所有配方，按照创建人组装成List<FormulaUserVo>返回
     *
     * @return 按创建人分组的配方列表
     */
    List<FormulaUserVo> listFormulasGroupByUser();

    /**
     * 锁定配方
     *
     * @param id 配方ID
     */
    void lockFormula(Long id);

    /**
     * 批量计算配方的total和wax值
     *
     * @param formulaIds 配方ID列表
     * @return 每个配方的total和wax计算结果列表
     */
    List<FormulaSummaryVo> calculateSummary(List<Long> formulaIds);

    /**
     * 导出配方对比Excel
     *
     * @param formulaIds 配方ID列表
     * @return Excel文件字节数组
     */
    void exportComparison(List<String> formulaIds, jakarta.servlet.http.HttpServletResponse response);

}
