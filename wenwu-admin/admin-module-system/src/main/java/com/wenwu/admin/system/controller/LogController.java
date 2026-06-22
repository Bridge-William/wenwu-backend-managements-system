package com.wenwu.admin.system.controller;

import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "日志管理")
@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @GetMapping("/operations")
    @Operation(summary = "操作日志列表")
    public Result<Map<String, Object>> listOperations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(logService.listOperations(page, size));
    }
}
