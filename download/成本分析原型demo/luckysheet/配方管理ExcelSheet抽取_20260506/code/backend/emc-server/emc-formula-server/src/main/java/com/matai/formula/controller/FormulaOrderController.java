package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.FormulaOrderBo;
import com.matai.formula.pojo.bo.FormulaOrderQuery;
import com.matai.formula.pojo.vo.FormulaOrderBatchRefVo;
import com.matai.formula.pojo.vo.FormulaOrderDetailVo;
import com.matai.formula.pojo.vo.FormulaOrderListVo;
import com.matai.formula.service.IFormulaOrderService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 配方检查下单控制器
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@RestController
@RequestMapping("/api/emc-formula/formula/order")
@RequiredArgsConstructor
@Tag(name = "配方检查下单", description = "配方检查下单相关接口")
public class FormulaOrderController {

    private final IFormulaOrderService formulaOrderService;

    /**
     * 分页查询配方检查下单列表
     */
    @PostMapping("/list-formula-order")
    @Operation(summary = "分页查询配方检查下单列表", description = "根据条件分页查询配方检查下单信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaOrderListVo>> list(@RequestBody FormulaOrderQuery query) {
        return ResponseUtil.success(formulaOrderService.listFormulaOrder(query));
    }

    /**
     * 查询配方检查下单详情
     */
    @GetMapping("/get-formula-order/{id}")
    @Operation(summary = "查询配方检查下单详情", description = "根据ID查询配方检查下单详细信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<FormulaOrderDetailVo> detail(@PathVariable Long id) {
        return ResponseUtil.success(formulaOrderService.getFormulaOrderById(id));
    }

    /**
     * 按配方ID查询全部生产记录（不过滤createBy）
     */
    @GetMapping("/list-by-formula/{formulaId}")
    @Operation(summary = "按配方ID查询全部生产记录", description = "根据配方ID查询该配方下全部生产记录，不限创建人，按下单时间倒序",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaOrderListVo>> listByFormulaId(@PathVariable Long formulaId) {
        return ResponseUtil.success(formulaOrderService.listByFormulaId(formulaId));
    }

    /**
     * 创建配方检查下单
     */
    @PostMapping("/create-formula-order")
    @Operation(summary = "创建配方检查下单", description = "创建新的配方检查下单",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated(Create.class) @RequestBody FormulaOrderBo bo) {
        return ResponseUtil.success(formulaOrderService.createFormulaOrder(bo));
    }

    /**
     * 更新配方检查下单
     */
    @PostMapping("/update-formula-order")
    @Operation(summary = "更新配方检查下单", description = "更新配方检查下单信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> update(@Validated(Update.class) @RequestBody FormulaOrderBo bo) {
        formulaOrderService.updateFormulaOrder(bo);
        return ResponseUtil.success();
    }

    /**
     * 删除配方检查下单
     */
    @PostMapping("/delete-formula-order/{id}")
    @Operation(summary = "删除配方检查下单", description = "逻辑删除配方检查下单",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> delete(@PathVariable Long id) {
        formulaOrderService.deleteFormulaOrder(id);
        return ResponseUtil.success();
    }

    /**
     * 查询配方最近一次下单记录
     */
    @GetMapping("/get-latest-by-formula/{formulaId}")
    @Operation(summary = "查询配方最近一次下单记录", description = "根据配方ID查询最近一次下单记录，用于填充工艺参数",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<FormulaOrderDetailVo> getLatestByFormula(@PathVariable Long formulaId) {
        return ResponseUtil.success(formulaOrderService.getLatestFormulaOrder(formulaId));
    }

    /**
     * 按产线查询可参考的历史批号（该产线全部已下单记录，不按订单状态过滤）
     */
    @GetMapping("/list-reference-batches-by-line")
    @Operation(summary = "按产线查询参考批号列表", description = "根据生产产线查询已有下单且批号非空的记录，不按订单状态过滤，用于工艺参数参考下拉",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaOrderBatchRefVo>> listReferenceBatchesByLine(
            @RequestParam("productionLine") String productionLine) {
        return ResponseUtil.success(formulaOrderService.listReferenceBatchNosByProductionLine(productionLine));
    }

    /**
     * 按批号 + 产线加载下单时的工艺参数（orderData JSON）
     */
    @GetMapping("/get-by-batch-and-line")
    @Operation(summary = "按批号与产线查询订单详情", description = "用于「根据批号更新工艺参数」回填 JSON 中的工艺配置",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<FormulaOrderDetailVo> getByBatchAndLine(@RequestParam("batchNo") String batchNo,
                                                   @RequestParam("productionLine") String productionLine) {
        return ResponseUtil.success(
                formulaOrderService.getFormulaOrderByBatchNoAndProductionLine(batchNo, productionLine));
    }

}
