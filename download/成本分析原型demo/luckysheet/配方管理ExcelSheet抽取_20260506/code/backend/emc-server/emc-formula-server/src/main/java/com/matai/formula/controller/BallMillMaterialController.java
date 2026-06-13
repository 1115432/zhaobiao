package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.pojo.bo.BallMillMaterialSearchQuery;
import com.matai.formula.pojo.vo.BallMillMaterialSearchVo;
import com.matai.formula.service.IBallMillMaterialService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 球磨料管理控制器
 *
 * @author HuYiBao
 * @date 2025-08-29
 */
@RestController
@RequestMapping("/api/emc-formula/ball-mill-material")
@RequiredArgsConstructor
@Tag(name = "球磨料管理", description = "球磨料管理相关接口")
public class BallMillMaterialController {

    private final IBallMillMaterialService ballMillMaterialService;

    /**
     * 球磨料数据检索
     *
     * @param query 查询条件
     * @return 球磨料检索结果
     */
    @PostMapping("/search")
    @Operation(summary = "球磨料数据检索", description = "支持按球磨料编码、批号、配方ID查询")
    public R<List<BallMillMaterialSearchVo>> searchBallMillMaterials(@RequestBody BallMillMaterialSearchQuery query) {
        List<BallMillMaterialSearchVo> list = ballMillMaterialService.searchBallMillMaterials(query);
        return ResponseUtil.success(list);
    }
}
