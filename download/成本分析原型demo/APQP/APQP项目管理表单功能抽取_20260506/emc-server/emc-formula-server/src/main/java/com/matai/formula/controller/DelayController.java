package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.dto.DelayApplyDto;
import com.matai.formula.pojo.dto.DelayApproveDto;
import com.matai.formula.service.IDelayService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 延期申请与审批控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/delay")
@Tag(name = "延期申请与审批", description = "APQP延期申请与审批相关接口")
@RequiredArgsConstructor
public class DelayController {

    private final IDelayService delayService;

    @PostMapping("/apply")
    @Operation(summary = "申请延期", description = "申请延期，返回延期记录ID",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> apply(@Validated @RequestBody DelayApplyDto dto) {
        return ResponseUtil.success(delayService.apply(dto));
    }

    @PostMapping("/approve")
    @Operation(summary = "审批延期", description = "审批延期申请",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> approve(@Validated @RequestBody DelayApproveDto dto) {
        return ResponseUtil.success(delayService.approve(dto));
    }
}
