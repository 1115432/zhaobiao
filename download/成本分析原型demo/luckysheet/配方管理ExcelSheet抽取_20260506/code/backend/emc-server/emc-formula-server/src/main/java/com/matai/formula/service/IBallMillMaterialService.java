package com.matai.formula.service;

import com.matai.formula.pojo.bo.BallMillMaterialSearchQuery;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.entity.BallMillMaterial;
import com.matai.formula.pojo.vo.BallMillMaterialSearchVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 球磨料服务接口
 *
 * @author Matai
 * @date 2025-01-20
 */
public interface IBallMillMaterialService {

    /**
     * 生成球磨料编码
     *
     * @param rawMaterialsMd5   原料信息MD5
     * @param rawMaterialsJson  原料信息JSON
     * @param ballMillMaterials 球磨原料列表
     * @return 球磨料编码
     */
    String generateBallMillMaterialCode(String rawMaterialsMd5, String rawMaterialsJson,
            List<MaterialProportionDto> ballMillMaterials);

    /**
     * 根据MD5查询球磨料
     *
     * @param rawMaterialsMd5 原料信息MD5
     * @return 球磨料信息
     */
    BallMillMaterial getBallMillMaterialByMd5(String rawMaterialsMd5);

    /**
     * 根据编码查询球磨料
     *
     * @param ballMillMaterialCode 球磨料编码
     * @return 球磨料信息
     */
    BallMillMaterial getBallMillMaterialByCode(String ballMillMaterialCode);

    /**
     * 创建球磨料关联记录
     *
     * @param ballMillMaterialId 球磨料ID
     * @param formulaId          配方ID
     * @param batchNo            批号
     */
    void createBallMillMaterialRelation(Long ballMillMaterialId, Long formulaId, String batchNo);

    /**
     * 球磨料数据检索（分页）
     *
     * @param query 查询条件
     * @return 球磨料数据检索结果
     */
    List<BallMillMaterialSearchVo> searchBallMillMaterials(BallMillMaterialSearchQuery query);

    /**
     * 更新球磨料的累积生产总量
     * 根据球磨料编码查询所有关联订单，累加每个订单中的球磨料计划生产量
     *
     * @param ballMillMaterialCode 球磨料编码
     */
    void updateTotalProduction(String ballMillMaterialCode);

    /**
     * 更新球磨料重量（球磨称重工序专用）
     *
     * @param ballMillMaterialCode 球磨料编码
     * @param actualWeight         实际称重重量
     * @param processTaskId        工序任务ID
     * @return 更新是否成功
     */
    boolean updateBallMillWeight(String ballMillMaterialCode, BigDecimal actualWeight, Long processTaskId);

    /**
     * 根据编码获取球磨料信息（包含详细信息）
     *
     * @param ballMillMaterialCode 球磨料编码
     * @return 球磨料信息，如果不存在返回null
     */
    BallMillMaterial getByCode(String ballMillMaterialCode);

    /**
     * 增加球磨料生产次数
     *
     * @param ballMillMaterialCode 球磨料编码
     * @param incrementCount       增加的次数，默认为1
     * @return 更新是否成功
     */
    boolean incrementProductionCount(String ballMillMaterialCode, Integer incrementCount);
}