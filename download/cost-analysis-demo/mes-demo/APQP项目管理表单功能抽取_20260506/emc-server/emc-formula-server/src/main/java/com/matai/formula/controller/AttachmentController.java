package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.AttachmentQuery;
import com.matai.formula.pojo.dto.AttachmentBindDto;
import com.matai.formula.pojo.vo.AttachmentListVo;
import com.matai.formula.service.IAttachmentService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 附件关联记录控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/attachment")
@Tag(name = "附件关联记录", description = "APQP附件关联记录管理相关接口（不含上传/下载）")
@RequiredArgsConstructor
public class AttachmentController {

    private final IAttachmentService attachmentService;

    @PostMapping("/bind")
    @Operation(summary = "绑定附件", description = "绑定附件到业务对象，返回附件关联ID",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> bind(@Validated @RequestBody AttachmentBindDto dto) {
        return ResponseUtil.success(attachmentService.bind(dto));
    }

    @PostMapping("/list")
    @Operation(summary = "查询附件关联列表", description = "按业务类型和业务ID查询附件关联列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<AttachmentListVo>> list(@Validated @RequestBody AttachmentQuery query) {
        return ResponseUtil.success(attachmentService.list(query));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除附件关联", description = "删除附件关联，返回ok/not_found",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> delete(@PathVariable Long id) {
        return ResponseUtil.success(attachmentService.delete(id));
    }
}
