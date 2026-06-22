package com.wenwu.admin.system.controller;

import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "内容审核")
@RestController
@RequestMapping("/api/admin/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    @Operation(summary = "待审核列表")
    public Result<Map<String, Object>> listPending(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(reviewService.listPending(page, size));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过")
    public Result<Void> approve(@PathVariable Long id) {
        reviewService.approve(id);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审核驳回")
    public Result<Void> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        reviewService.reject(id, body.getOrDefault("reason", "未填写原因"));
        return Result.success();
    }
}
