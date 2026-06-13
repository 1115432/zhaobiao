package com.matai.formula.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.core.util.CollectionUtil;
import com.matai.formula.dao.BallMillMaterialMapper;
import com.matai.formula.dao.BallMillMaterialRelationMapper;
import com.matai.formula.dao.FormulaOrderMapper;
import com.matai.formula.pojo.bo.BallMillMaterialSearchQuery;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.entity.BallMillMaterial;
import com.matai.formula.pojo.entity.BallMillMaterialRelation;
import com.matai.formula.pojo.vo.BallMillMaterialSearchVo;
import com.matai.formula.service.IBallMillMaterialService;
import com.matai.formula.util.BallMillCodeGenerator;
import com.matai.formula.util.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 球磨料服务实现类
 *
 * @author Matai
 * @date 2025-01-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BallMillMaterialServiceImpl implements IBallMillMaterialService {

    private final BallMillMaterialMapper ballMillMaterialMapper;
    private final BallMillMaterialRelationMapper ballMillMaterialRelationMapper;
    private final FormulaOrderMapper formulaOrderMapper;
    private final BallMillCodeGenerator ballMillCodeGenerator;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateBallMillMaterialCode(String rawMaterialsMd5, String rawMaterialsJson,
            List<MaterialProportionDto> ballMillMaterials) {
        // 先检查是否已存在相同MD5的球磨料
        BallMillMaterial existing = getBallMillMaterialByMd5(rawMaterialsMd5);
        if (existing != null) {
            return existing.getMaterialCode();
        }

        // 生成新的球磨料编码（使用统一的工具类）
        String materialCode = ballMillCodeGenerator.generate();

        // 创建新的球磨料记录
        BallMillMaterial ballMillMaterial = new BallMillMaterial();
        ballMillMaterial.setMaterialCode(materialCode);
        ballMillMaterial.setFirstProductionTime(LocalDateTime.now());
        ballMillMaterial.setTotalProduction(BigDecimal.ZERO); // 初始累计生产总量为0
        ballMillMaterial.setRawMaterialsMd5(rawMaterialsMd5);
        ballMillMaterial.setJson(rawMaterialsJson);

        ballMillMaterialMapper.insert(ballMillMaterial);

        log.info("创建新球磨料记录成功，编码: {}, MD5: {}", materialCode, rawMaterialsMd5);

        return materialCode;
    }

    @Override
    public BallMillMaterial getBallMillMaterialByMd5(String rawMaterialsMd5) {
        return ballMillMaterialMapper.selectByMd5(rawMaterialsMd5);
    }

    @Override
    public BallMillMaterial getBallMillMaterialByCode(String ballMillMaterialCode) {
        return ballMillMaterialMapper.selectByCode(ballMillMaterialCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createBallMillMaterialRelation(Long ballMillMaterialId, Long formulaId, String batchNo) {
        BallMillMaterialRelation relation = new BallMillMaterialRelation();
        relation.setBallMillMaterialId(ballMillMaterialId);
        relation.setFormulaId(formulaId);
        relation.setBatchNo(batchNo);

        ballMillMaterialRelationMapper.insert(relation);
    }

    @Override
    public List<BallMillMaterialSearchVo> searchBallMillMaterials(BallMillMaterialSearchQuery query) {
        // 设置分页和排序
        PageUtil.buildSort(query.getSortParam(), Map.of(
                "ballMillMaterialCode", "bmm.material_code",
                "firstProductionTime", "bmm.first_production_time",
                "totalProduction", "bmm.total_production"));
        PageUtil.startPage(query.getPageParam());

        // 执行查询
        List<BallMillMaterialSearchVo> list = ballMillMaterialMapper.searchBallMillMaterials(query);

        if (CollectionUtil.isEmpty(list)) {
            return PageUtil.emptyPage(query.getPageParam());
        }

        // 为每个球磨料查询配方名列表和批号列表
        for (BallMillMaterialSearchVo vo : list) {
            // 解析JSON中的原料名列表
            vo.setMaterialNames(parseMaterialNamesFromJson(vo.getJson()));

            // 分开查询配方名列表
            List<String> formulaNames = ballMillMaterialMapper.getFormulaNamesByBallMillMaterialId(vo.getId());
            vo.setFormulaNames(formulaNames);

            // 分开查询批号列表
            List<String> batchNos = ballMillMaterialMapper.getBatchNosByBallMillMaterialId(vo.getId());
            vo.setBatchNos(batchNos);

            vo.setJson(null);
        }

        return list;
    }

    /**
     * 从JSON中解析原料名列表
     */
    private List<String> parseMaterialNamesFromJson(String json) {
        try {
            if (json == null || json.trim().isEmpty()) {
                return new ArrayList<>();
            }

            Map<String, Object> jsonMap = objectMapper.readValue(json, new TypeReference<>() {
            });
            List<Map<String, Object>> materials = (List<Map<String, Object>>) jsonMap.get("materials");

            if (materials == null) {
                return new ArrayList<>();
            }

            return materials.stream()
                    .map(material -> (String) material.get("materialName"))
                    .filter(name -> name != null && !name.trim().isEmpty())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("解析原料JSON失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTotalProduction(String ballMillMaterialCode) {
        try {
            // 1. 查询所有相关订单的JSON数据
            List<String> orderJsonList = formulaOrderMapper.getJsonDataByBallMillMaterialCode(ballMillMaterialCode);

            // 2. 计算历史订单中的球磨料计划生产量总和（从 ballMillHeader.requiredWeight 获取）
            BigDecimal historicalTotal = BigDecimal.ZERO;

            for (String orderJson : orderJsonList) {
                if (orderJson != null && !orderJson.trim().isEmpty()) {
                    try {
                        Map<String, Object> jsonMap = objectMapper.readValue(orderJson,
                                new TypeReference<>() {
                                });

                        // 优先从 ballMillHeader.requiredWeight 获取球磨料计划生产量
                        BigDecimal orderRequiredWeight = null;
                        Object ballMillHeader = jsonMap.get("ballMillHeader");
                        if (ballMillHeader instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> headerMap = (Map<String, Object>) ballMillHeader;
                            Object requiredWeight = headerMap.get("requiredWeight");
                            if (requiredWeight != null) {
                                try {
                                    orderRequiredWeight = new BigDecimal(requiredWeight.toString());
                                } catch (NumberFormatException e) {
                                    log.warn("解析 ballMillHeader.requiredWeight 失败: {}", requiredWeight);
                                }
                            }
                        }

                        // 备选：从 ballMillConfig.weight 获取
                        if (orderRequiredWeight == null) {
                            Object ballMillConfig = jsonMap.get("ballMillConfig");
                            if (ballMillConfig instanceof Map) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> configMap = (Map<String, Object>) ballMillConfig;
                                Object weight = configMap.get("weight");
                                if (weight != null) {
                                    try {
                                        orderRequiredWeight = new BigDecimal(weight.toString());
                                    } catch (NumberFormatException e) {
                                        log.warn("解析 ballMillConfig.weight 失败: {}", weight);
                                    }
                                }
                            }
                        }

                        if (orderRequiredWeight != null) {
                            historicalTotal = historicalTotal.add(orderRequiredWeight);
                        }
                    } catch (Exception e) {
                        log.warn("解析订单JSON数据失败，跳过该条记录: {}", e.getMessage());
                    }
                }
            }

            // 3. 历史订单已包含当前刚插入的订单，直接使用历史总量作为新总量
            // 注意：此方法在订单插入后调用，查询的历史订单已包含当前订单
            BigDecimal newTotalProduction = historicalTotal;

            // 4. 更新球磨料的累积生产总量
            ballMillMaterialMapper.updateTotalProduction(ballMillMaterialCode, newTotalProduction);

            log.info("更新球磨料累积生产总量成功，编码: {}, 总量: {}",
                    ballMillMaterialCode, newTotalProduction);

        } catch (Exception e) {
            log.error("更新球磨料累积生产总量失败，编码: {}", ballMillMaterialCode, e);
            throw new RuntimeException("更新球磨料累积生产总量失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBallMillWeight(String ballMillMaterialCode, BigDecimal actualWeight, Long processTaskId) {
        try {
            // 参数校验
            if (ballMillMaterialCode == null || ballMillMaterialCode.trim().isEmpty()) {
                log.warn("球磨料编码不能为空");
                return false;
            }
            if (actualWeight == null || actualWeight.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("实际称重重量必须大于0，当前值: {}", actualWeight);
                return false;
            }

            // 检查球磨料是否存在
            BallMillMaterial ballMillMaterial = getBallMillMaterialByCode(ballMillMaterialCode);
            if (ballMillMaterial == null) {
                log.warn("球磨料不存在，编码: {}", ballMillMaterialCode);
                return false;
            }

            // 更新球磨料重量
            int updateCount = ballMillMaterialMapper.updateBallMillWeight(ballMillMaterialCode, actualWeight);

            if (updateCount > 0) {
                log.info("球磨称重更新成功，编码: {}, 称重重量: {}, 工序任务ID: {}",
                        ballMillMaterialCode, actualWeight, processTaskId);
                return true;
            } else {
                log.warn("球磨称重更新失败，编码: {}, 称重重量: {}", ballMillMaterialCode, actualWeight);
                return false;
            }
        } catch (Exception e) {
            log.error("球磨称重更新异常，编码: {}, 称重重量: {}", ballMillMaterialCode, actualWeight, e);
            throw new RuntimeException("球磨称重更新失败: " + e.getMessage(), e);
        }
    }

    @Override
    public BallMillMaterial getByCode(String ballMillMaterialCode) {
        try {
            if (ballMillMaterialCode == null || ballMillMaterialCode.trim().isEmpty()) {
                log.warn("球磨料编码不能为空");
                return null;
            }

            BallMillMaterial ballMillMaterial = ballMillMaterialMapper.selectByCode(ballMillMaterialCode);
            if (ballMillMaterial != null) {
                log.debug("查询球磨料成功，编码: {}", ballMillMaterialCode);
            } else {
                log.debug("球磨料不存在，编码: {}", ballMillMaterialCode);
            }

            return ballMillMaterial;
        } catch (Exception e) {
            log.error("查询球磨料异常，编码: {}", ballMillMaterialCode, e);
            throw new RuntimeException("查询球磨料失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean incrementProductionCount(String ballMillMaterialCode, Integer incrementCount) {
        try {
            // 参数校验
            if (ballMillMaterialCode == null || ballMillMaterialCode.trim().isEmpty()) {
                log.warn("球磨料编码不能为空");
                return false;
            }
            if (incrementCount == null || incrementCount <= 0) {
                log.warn("增加次数必须大于0，当前值: {}", incrementCount);
                return false;
            }

            // 检查球磨料是否存在
            BallMillMaterial ballMillMaterial = getBallMillMaterialByCode(ballMillMaterialCode);
            if (ballMillMaterial == null) {
                log.warn("球磨料不存在，编码: {}", ballMillMaterialCode);
                return false;
            }

            // 增加生产次数
            int updateCount = ballMillMaterialMapper.incrementProductionCount(ballMillMaterialCode, incrementCount);

            if (updateCount > 0) {
                log.info("球磨料生产次数增加成功，编码: {}, 增加次数: {}", ballMillMaterialCode, incrementCount);
                return true;
            } else {
                log.warn("球磨料生产次数增加失败，编码: {}, 增加次数: {}", ballMillMaterialCode, incrementCount);
                return false;
            }
        } catch (Exception e) {
            log.error("球磨料生产次数增加异常，编码: {}, 增加次数: {}", ballMillMaterialCode, incrementCount, e);
            throw new RuntimeException("球磨料生产次数增加失败: " + e.getMessage(), e);
        }
    }
}