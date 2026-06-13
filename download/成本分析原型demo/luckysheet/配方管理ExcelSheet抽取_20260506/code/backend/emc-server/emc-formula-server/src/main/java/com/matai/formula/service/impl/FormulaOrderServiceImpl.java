package com.matai.formula.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.FormulaOrderMapper;
import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.pojo.bo.FormulaOrderBo;
import com.matai.formula.pojo.bo.FormulaOrderQuery;
import com.matai.formula.pojo.entity.BallMillMaterial;
import com.matai.formula.pojo.entity.FormulaOrder;
import com.matai.formula.pojo.vo.FormulaDetailVo;
import com.matai.formula.pojo.vo.FormulaOrderBatchRefVo;
import com.matai.formula.pojo.vo.FormulaOrderDetailVo;
import com.matai.formula.pojo.vo.FormulaOrderListVo;
import com.matai.formula.service.IBallMillMaterialService;
import com.matai.formula.service.IFormulaOrderService;
import com.matai.formula.service.IFormulaService;
import com.matai.formula.service.IProcessTaskService;
import com.matai.formula.util.BallMillBatchNoGenerator;
import com.matai.formula.util.BatchNoGenerator;
import com.matai.formula.util.PageUtil;
import com.matai.json.util.JsonUtil;
import com.matai.sso.api.client.UserClient;
import com.matai.sso.api.dto.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 配方检查下单服务实现类
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FormulaOrderServiceImpl extends ServiceImpl<FormulaOrderMapper, FormulaOrder>
        implements IFormulaOrderService {

    private final FormulaOrderMapper formulaOrderMapper;
    private final IFormulaService formulaService;
    private final IBallMillMaterialService ballMillMaterialService;
    private final BallMillBatchNoGenerator ballMillBatchNoGenerator;
    private final UserClient userClient;

    @Autowired
    @Lazy
    private IProcessTaskService processTaskService;

    @Override
    public List<FormulaOrderListVo> listFormulaOrder(FormulaOrderQuery query) {
        // 添加当前用户ID过滤条件
        Long currentUserId = LoginUtil.getLoginUserId();
        query.setCreateBy(currentUserId);

        PageUtil.buildSort(query.getSortParam(), Map.of(
                "batchNo", "batch_no",
                "maxParticleSize", "max_particle_size",
                "issuerId", "issuer_id",
                "ballMillMaterialCode", "ball_mill_material_code",
                "ballMillBatchNo", "ball_mill_batch_no",
                "productionLine", "production_line",
                "createTime", "create_time",
                "updateTime", "update_time"));
        PageUtil.startPage(query.getPageParam());
        List<FormulaOrder> list = formulaOrderMapper.listByQuery(query);
        List<FormulaOrderListVo> voList = PageUtil.convertPage(list, FormulaOrderListVo.class);

        // 处理每个VO的JSON字段，转换为orderData
        for (int i = 0; i < voList.size(); i++) {
            FormulaOrderListVo vo = voList.get(i);
            FormulaOrder entity = list.get(i);

            // 解析JSON字段为Map
            if (Objects.nonNull(entity.getJson())) {
                try {
                    Object jsonData = JsonUtil.parseObject(entity.getJson(), Object.class);
                    vo.setOrderData((Map<String, Object>) jsonData);
                } catch (Exception e) {
                    log.warn("解析配方检查下单JSON数据失败: {}", e.getMessage());
                    vo.setOrderData(null);
                }
            }
        }

        return voList;
    }

    @Override
    public FormulaOrderDetailVo getFormulaOrder(Long id) {
        // 获取当前用户ID
        Long currentUserId = LoginUtil.getLoginUserId();

        FormulaOrder formulaOrder = formulaOrderMapper.selectOne(
                new LambdaQueryWrapper<FormulaOrder>()
                        .eq(FormulaOrder::getId, id)
                        .eq(FormulaOrder::getCreateBy, currentUserId), false);
        if (Objects.isNull(formulaOrder)) {
            throw new MataiException("配方检查下单不存在或无权限访问");
        }

        FormulaOrderDetailVo detailVo = new FormulaOrderDetailVo();
        BeanUtils.copyProperties(formulaOrder, detailVo);

        // 解析JSON字段为Object
        if (Objects.nonNull(formulaOrder.getJson())) {
            try {
                Object jsonData = JsonUtil.parseObject(formulaOrder.getJson(), Object.class);
                detailVo.setOrderData((Map<String, Object>) jsonData);
            } catch (Exception e) {
                log.warn("解析配方检查下单JSON数据失败: {}", e.getMessage());
                detailVo.setOrderData(null);
            }
        }

        return detailVo;
    }

    @Override
    public List<FormulaOrderListVo> listByFormulaId(Long formulaId) {
        if (formulaId == null) {
            throw new MataiException("配方ID不能为空");
        }

        String formulaName = null;
        try {
            FormulaDetailVo formula = formulaService.getFormula(formulaId);
            formulaName = formula == null ? null : formula.getFormulaName();
        } catch (Exception e) {
            log.warn("查询配方名称失败，formulaId: {}", formulaId, e);
        }

        List<FormulaOrder> list = formulaOrderMapper.listByFormulaId(formulaId);
        if (list == null || list.isEmpty()) {
            return List.of();
        }

        Map<Long, String> userNameCache = new HashMap<>();
        String finalFormulaName = formulaName;
        return list.stream().map(entity -> {
            FormulaOrderListVo vo = new FormulaOrderListVo();
            BeanUtils.copyProperties(entity, vo);

            // 解析JSON字段为Map
            Map<String, Object> orderData = null;
            if (Objects.nonNull(entity.getJson())) {
                try {
                    orderData = JsonUtil.parseMap(entity.getJson());
                } catch (Exception e) {
                    log.warn("解析配方检查下单JSON数据失败，id: {}", entity.getId(), e);
                }
            }
            vo.setOrderData(orderData);

            // 配方名称（优先取JSON中的formulaName，其次取配方表）
            if (orderData != null && orderData.get("formulaName") instanceof String jsonFormulaName
                    && StrUtil.isNotBlank(jsonFormulaName)) {
                vo.setFormulaName(jsonFormulaName);
            } else if (StrUtil.isNotBlank(finalFormulaName)) {
                vo.setFormulaName(finalFormulaName);
            }

            // 状态文本
            vo.setStatusText(getStatusText(entity.getStatus()));

            // 创建人姓名
            vo.setCreateByName(getUserName(entity.getCreateBy(), userNameCache));
            // 发单人姓名（若存在）
            vo.setIssuerName(getUserName(entity.getIssuerId(), userNameCache));
            return vo;
        }).toList();
    }

    @Override
    public FormulaOrderDetailVo getFormulaOrderById(Long id) {
        FormulaOrder formulaOrder = formulaOrderMapper.selectOne(
                new LambdaQueryWrapper<FormulaOrder>()
                        .eq(FormulaOrder::getId, id), false);
        if (Objects.isNull(formulaOrder)) {
            throw new MataiException("配方检查下单不存在");
        }

        FormulaOrderDetailVo detailVo = new FormulaOrderDetailVo();
        BeanUtils.copyProperties(formulaOrder, detailVo);

        // 解析JSON字段为Object
        Map<String, Object> orderData = null;
        if (Objects.nonNull(formulaOrder.getJson())) {
            try {
                orderData = JsonUtil.parseMap(formulaOrder.getJson());
                detailVo.setOrderData(orderData);
            } catch (Exception e) {
                log.warn("解析配方检查下单JSON数据失败: {}", e.getMessage());
                detailVo.setOrderData(null);
            }
        }

        // 配方名称（优先取JSON中的formulaName，其次取配方表）
        if (StrUtil.isBlank(detailVo.getFormulaName())) {
            if (orderData != null && orderData.get("formulaName") instanceof String jsonFormulaName
                    && StrUtil.isNotBlank(jsonFormulaName)) {
                detailVo.setFormulaName(jsonFormulaName);
            } else if (detailVo.getFormulaId() != null) {
                try {
                    FormulaDetailVo formula = formulaService.getFormula(detailVo.getFormulaId());
                    if (formula != null && StrUtil.isNotBlank(formula.getFormulaName())) {
                        detailVo.setFormulaName(formula.getFormulaName());
                    }
                } catch (Exception e) {
                    log.warn("查询配方名称失败，formulaId: {}", detailVo.getFormulaId(), e);
                }
            }
        }

        // 发单人姓名（若缺失则补充）
        if (detailVo.getIssuerId() != null && StrUtil.isBlank(detailVo.getIssuerName())) {
            detailVo.setIssuerName(getUserName(detailVo.getIssuerId(), new HashMap<>()));
        }

        return detailVo;
    }

    private String getStatusText(com.matai.formula.enums.FormulaOrderStatusEnum status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case PENDING -> "待排产";
            case SUSPENDED -> "挂起中";
            case IN_PRODUCTION -> "生产中";
            case COMPLETED -> "已完成";
            case WAIT_SPLIT -> "待分解";
            case HAS_ARCHIVED -> "已归档";
        };
    }

    private String getUserName(Long userId, Map<Long, String> cache) {
        if (userId == null) {
            return null;
        }
        if (cache.containsKey(userId)) {
            return cache.get(userId);
        }
        String name = null;
        try {
            User user = userClient.info(userId);
            name = user == null ? null : user.getUserName();
        } catch (Exception e) {
            log.warn("查询用户信息失败，userId: {}", userId, e);
        }
        cache.put(userId, name);
        return name;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFormulaOrder(FormulaOrderBo formulaOrderBo) {
        // 验证配方是否存在
        if (Objects.isNull(formulaService.getFormula(formulaOrderBo.getFormulaId()))) {
            throw new MataiException("配方不存在");
        }

        FormulaOrder formulaOrder = new FormulaOrder();
        BeanUtils.copyProperties(formulaOrderBo, formulaOrder);

        // 设置创建者ID
        Long currentUserId = LoginUtil.getLoginUserId();
        formulaOrder.setCreateBy(currentUserId);

        // 生成配方单批号（由后端自动生成）
        String generatedBatchNo = generateFormulaBatchNo(formulaOrderBo);
        formulaOrder.setBatchNo(generatedBatchNo);
        log.info("配方订单批号自动生成 - 批号: {}, 是否试验料: {}, 产品类型: {}",
                generatedBatchNo, formulaOrderBo.getIsTestMaterial(), formulaOrderBo.getProductType());

        // 如果有球磨单，生成球磨批号和球磨型号
        String generatedBallMillBatchNo = null;
        String ballMillCode = null;
        if (StrUtil.isNotBlank(formulaOrderBo.getBallMillMaterialCode())) {
            generatedBallMillBatchNo = ballMillBatchNoGenerator.generate();
            ballMillCode = formulaOrderBo.getBallMillMaterialCode();
            formulaOrder.setBallMillBatchNo(generatedBallMillBatchNo);
            formulaOrder.setBallMillMaterialCode(ballMillCode);
            log.info("球磨单批号自动生成 - 批号: {}, 球磨型号: {}", generatedBallMillBatchNo, ballMillCode);
        }

        // 将生成的批号写入orderData（extractInfo），确保查询时能获取到正确的批号
        Map<String, Object> orderData = formulaOrderBo.getOrderData();
        if (orderData != null) {
            // 写入配方单批号
            orderData.put("batchNumber", generatedBatchNo);

            // 如果有球磨单，写入球磨相关信息
            if (generatedBallMillBatchNo != null) {
                orderData.put("ballMillBatchNo", generatedBallMillBatchNo);
                orderData.put("ballMillMaterialCode", ballMillCode);

                // 更新ballMillHeader中的批号和型号
                if (orderData.containsKey("ballMillHeader")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> ballMillHeader = (Map<String, Object>) orderData.get("ballMillHeader");
                    if (ballMillHeader != null) {
                        ballMillHeader.put("batchNumber", generatedBallMillBatchNo);
                        ballMillHeader.put("ballMillBatchNo", generatedBallMillBatchNo);
                        ballMillHeader.put("ballMillCode", ballMillCode);
                    }
                }
            }

            formulaOrder.setJson(JsonUtil.toJsonString(orderData));
            log.info("批号已写入orderData - batchNumber: {}, ballMillBatchNo: {}, ballMillCode: {}",
                    generatedBatchNo, generatedBallMillBatchNo, ballMillCode);
        } else {
            // 如果没有orderData，创建一个包含批号的JSON
            Map<String, Object> newOrderData = new HashMap<>();
            newOrderData.put("batchNumber", generatedBatchNo);
            if (generatedBallMillBatchNo != null) {
                newOrderData.put("ballMillBatchNo", generatedBallMillBatchNo);
                newOrderData.put("ballMillMaterialCode", ballMillCode);
            }
            formulaOrder.setJson(JsonUtil.toJsonString(newOrderData));
        }

        formulaOrderMapper.insert(formulaOrder);

        // 下单后立即拆解工序任务
        processTaskService.splitOrderToTasks(formulaOrder.getId(), ProcessTaskOrderType.FORMULA);

        // 如果有球磨料编码，创建球磨料关联记录
        if (StrUtil.isNotBlank(formulaOrderBo.getBallMillMaterialCode())) {

            String originalBallMillMaterialCode = formulaOrderBo.getBallMillMaterialCode().trim();

            // 根据球磨料编码查找球磨料
            BallMillMaterial ballMillMaterial = ballMillMaterialService
                    .getBallMillMaterialByCode(originalBallMillMaterialCode);

            if (Objects.nonNull(ballMillMaterial)) {
                // 创建球磨料关联记录，使用自动生成的批号
                ballMillMaterialService.createBallMillMaterialRelation(
                        ballMillMaterial.getId(),
                        formulaOrder.getFormulaId(),
                        generatedBallMillBatchNo);

                // 更新球磨料的累积生产总量
                ballMillMaterialService.updateTotalProduction(originalBallMillMaterialCode);
                log.info("配方订单创建成功，已更新球磨料累积生产总量 - 球磨料编码: {}",
                        originalBallMillMaterialCode);

                log.info("配方订单创建成功，已创建球磨料关联记录 - 球磨料编码: {}, 球磨料ID: {}, 配方ID: {}, 球磨批号: {}",
                        originalBallMillMaterialCode, ballMillMaterial.getId(),
                        formulaOrder.getFormulaId(), generatedBallMillBatchNo);
            } else {
                log.warn("配方订单创建成功，但未找到对应的球磨料 - 球磨料编码: {}", originalBallMillMaterialCode);
            }
        }

        return formulaOrder.getId();
    }

    /**
     * 生成配方单批号
     * 半成品：7位，Y(年末尾1位) + 周次(2位) + 批次号(4位)
     * 成品：8位，Y(年末尾1位) + 周次(2位) + 批次号(4位) + 字母(U/V/W/X/Y/Z循环)
     * 试验料范围：0001-0099，量产范围：0101-0199
     */
    private String generateFormulaBatchNo(FormulaOrderBo bo) {
        boolean isTestMaterial = Boolean.TRUE.equals(bo.getIsTestMaterial());
        Integer productType = bo.getProductType();

        // 查询当前周最大批次序号（根据试验料/量产分别查询）
        String weekPrefix = BatchNoGenerator.getCurrentWeekPrefix();
        Integer maxSeq;
        if (isTestMaterial) {
            // 试验料：查询0001-0099范围内的最大序号
            maxSeq = formulaOrderMapper.getMaxTestMaterialBatchNoSeq(weekPrefix);
        } else {
            // 量产：查询0101-0199范围内的最大序号
            maxSeq = formulaOrderMapper.getMaxBatchBatchNoSeq(weekPrefix);
        }

        // 根据产品类型生成批号
        if (productType != null && productType == 2) {
            // 成品：8位
            return BatchNoGenerator.generateProductBatchNo(isTestMaterial, maxSeq);
        } else {
            // 半成品（默认）：7位
            return BatchNoGenerator.generateHalfProductBatchNo(isTestMaterial, maxSeq);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateFormulaOrder(FormulaOrderBo formulaOrderBo) {
        // 获取当前用户ID
        Long currentUserId = LoginUtil.getLoginUserId();

        FormulaOrder existingOrder = formulaOrderMapper.selectOne(
                new LambdaQueryWrapper<FormulaOrder>()
                        .eq(FormulaOrder::getId, formulaOrderBo.getId())
                        .eq(FormulaOrder::getCreateBy, currentUserId), false);
        if (Objects.isNull(existingOrder)) {
            throw new MataiException("配方检查下单不存在或无权限修改");
        }

        // 验证配方是否存在
        if (Objects.isNull(formulaService.getFormula(formulaOrderBo.getFormulaId()))) {
            throw new MataiException("配方不存在");
        }

        FormulaOrder formulaOrder = new FormulaOrder();
        BeanUtils.copyProperties(formulaOrderBo, formulaOrder);

        // 直接保存前端传入的JSON数据
        if (Objects.nonNull(formulaOrderBo.getOrderData())) {
            formulaOrder.setJson(JsonUtil.toJsonString(formulaOrderBo.getOrderData()));
        }

        int result = formulaOrderMapper.updateById(formulaOrder);
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteFormulaOrder(Long id) {
        // 获取当前用户ID
        Long currentUserId = LoginUtil.getLoginUserId();

        FormulaOrder existingOrder = formulaOrderMapper.selectOne(
                new LambdaQueryWrapper<FormulaOrder>()
                        .eq(FormulaOrder::getId, id)
                        .eq(FormulaOrder::getCreateBy, currentUserId), false);
        if (Objects.isNull(existingOrder)) {
            throw new MataiException("配方检查下单不存在或无权限删除");
        }

        int result = formulaOrderMapper.deleteById(id);
        return result > 0;
    }

    @Override
    public FormulaOrderDetailVo getLatestFormulaOrder(Long formulaId) {
        FormulaOrder formulaOrder = formulaOrderMapper.getLatestByFormulaId(formulaId);
        if (Objects.isNull(formulaOrder)) {
            return null;
        }
        return buildDetailVoFromEntity(formulaOrder);
    }

    @Override
    public List<FormulaOrderBatchRefVo> listReferenceBatchNosByProductionLine(String productionLine) {
        if (StrUtil.isBlank(productionLine)) {
            return List.of();
        }
        List<FormulaOrderBatchRefVo> list =
                formulaOrderMapper.listReferenceBatchNosByProductionLine(productionLine.trim());
        return list == null ? List.of() : list;
    }

    @Override
    public FormulaOrderDetailVo getFormulaOrderByBatchNoAndProductionLine(String batchNo, String productionLine) {
        if (StrUtil.isBlank(batchNo) || StrUtil.isBlank(productionLine)) {
            throw new MataiException("批号与产线不能为空");
        }
        FormulaOrder formulaOrder = formulaOrderMapper.getByBatchNoAndProductionLine(batchNo.trim(),
                productionLine.trim());
        if (Objects.isNull(formulaOrder)) {
            throw new MataiException("未找到该批号在该产线下已保存的订单数据");
        }
        return buildDetailVoFromEntity(formulaOrder);
    }

    private FormulaOrderDetailVo buildDetailVoFromEntity(FormulaOrder formulaOrder) {
        FormulaOrderDetailVo detailVo = new FormulaOrderDetailVo();
        BeanUtils.copyProperties(formulaOrder, detailVo);
        if (Objects.nonNull(formulaOrder.getJson())) {
            try {
                Object jsonData = JsonUtil.parseObject(formulaOrder.getJson(), Object.class);
                detailVo.setOrderData((Map<String, Object>) jsonData);
            } catch (Exception e) {
                log.warn("解析配方检查下单JSON数据失败: {}", e.getMessage());
            }
        }
        return detailVo;
    }
}