package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.dto.ReviewHandleDto;
import com.matai.formula.service.IReviewService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 评审处理控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/review")
@Tag(name = "评审处理", description = "APQP评审处理相关接口")
@RequiredArgsConstructor
public class ReviewController {

    private final IReviewService reviewService;

    @PostMapping("/handle")
    @Operation(summary = "处理评审", description = "处理评审任务（通过/驳回）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> handle(@Validated @RequestBody ReviewHandleDto dto) {
        return ResponseUtil.success(reviewService.handle(dto));
    }

    @PostMapping("/pending-task-id")
    @Operation(summary = "获取待评审任务ID", description = "按表单实例ID与修订版本查询待评审任务ID",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> getPendingTaskId(@RequestParam Long projectFormId, @RequestParam Integer revision) {
        return ResponseUtil.success(reviewService.getPendingTaskId(projectFormId, revision));
    }
}
