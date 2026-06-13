package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.HazardousSubstanceQuery;
import com.matai.formula.pojo.dto.HazardousSubstanceUpdateDto;
import com.matai.formula.pojo.dto.HazardousSubstanceUploadDto;
import com.matai.formula.pojo.vo.HazardousSubstanceHistoryVo;
import com.matai.formula.pojo.vo.HazardousSubstanceVo;
import com.matai.formula.service.IHazardousSubstanceService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emc-apqp/hazardous-substance")
@Tag(name = "有害物质管理", description = "客户有害物质管理相关接口")
@RequiredArgsConstructor
public class HazardousSubstanceController {

    private final IHazardousSubstanceService hazardousSubstanceService;

    @PostMapping("/page")
    @Operation(summary = "分页查询有害物质列表", description = "分页查询客户有害物质最新记录",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<HazardousSubstanceVo>> page(@RequestBody @Validated HazardousSubstanceQuery query) {
        return ResponseUtil.success(hazardousSubstanceService.page(query));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传有害物质文件", description = "支持多客户多文件上传",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> upload(@Validated HazardousSubstanceUploadDto dto) {
        hazardousSubstanceService.upload(dto);
        return ResponseUtil.success();
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "更新有害物质文件", description = "更新文件并生成新版本",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> update(@PathVariable("id") Long id, @Validated HazardousSubstanceUpdateDto dto) {
        hazardousSubstanceService.update(id, dto);
        return ResponseUtil.success();
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除有害物质文件", description = "逻辑删除主表和历史表记录",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> delete(@PathVariable("id") Long id) {
        hazardousSubstanceService.delete(id);
        return ResponseUtil.success();
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除有害物质文件", description = "根据文件ID列表批量删除",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Integer> batchDelete(@RequestBody List<Long> ids) {
        int count = hazardousSubstanceService.batchDelete(ids);
        return ResponseUtil.success(count);
    }

    @GetMapping("/history/{substanceId}")
    @Operation(summary = "查询有害物质更新履历", description = "按文件记录ID查询更新履历",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<HazardousSubstanceHistoryVo>> getHistory(@PathVariable("substanceId") Long substanceId) {
        return ResponseUtil.success(hazardousSubstanceService.getHistory(substanceId));
    }
}
