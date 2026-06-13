package com.matai.formula.service;

import com.matai.formula.pojo.bo.MaterialBo;
import com.matai.formula.pojo.bo.MaterialQuery;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.vo.MaterialDetailVo;
import com.matai.formula.pojo.vo.MaterialListVo;
import com.matai.formula.pojo.vo.MaterialPsdVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 原料基础信息服务接口
 *
 * @author Matai
 * @date 2025-08-04
 */
public interface IMaterialService {

    /**
     * 根据查询条件查询原料列表
     *
     * @param bo 查询参数
     * @return 原料列表
     */
    List<MaterialListVo> listByQuery(MaterialQuery bo);

    /**
     * 根据ID获取原料详情
     *
     * @param id 主键ID
     * @return 原料详情
     */
    MaterialDetailVo getMaterialById(Long id);

    /**
     * 创建原料
     *
     * @param bo 原料
     * @return 创建后的原料ID
     */
    Long createMaterial(MaterialBo bo);

    /**
     * 更新原料
     *
     * @param bo 原料
     */
    void updateMaterial(MaterialBo bo);

    /**
     * 删除原料
     *
     * @param ids 主键ID
     */
    void deleteMaterial(Collection<Long> ids);

    /**
     * 查询粒度数据
     * @param ids
     * @return
     */
    List<MaterialPsdVo> listPsd(Collection<Long> ids);

    /**
     * 计算粒度数据
     * @param proportions
     * @return
     */
    PsdDto calculatePsd(List<MaterialProportionDto> proportions);

    /**
     * 设置原料名
     * @param list
     * @param getId
     * @param setName
     * @param <T>
     */
    <T> void format(List<T> list, Function<T, Long> getId, BiConsumer<T, String> setName);

    /**
     * 根据原料ID列表获取B/H信息映射
     *
     * @param materialIds 原料ID列表
     * @return 原料ID与B/H的映射关系
     */
    Map<Long, Integer> getMaterialBhMap(List<Long> materialIds);

    /**
     * 预览下一中间体原料代码（不占用流水号，仅展示）
     *
     * @param categoryId 中间体分类ID
     * @return 预览编码
     */
    String previewIntermediateMaterialCode(Long categoryId);
}
