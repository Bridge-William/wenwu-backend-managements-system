package com.wenwu.admin.system.controller;

import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.service.BackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "备份管理")
@RestController
@RequestMapping("/api/admin/backup")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService backupService;

    @GetMapping
    @Operation(summary = "备份列表")
    public Result<List<Map<String, Object>>> list() {
        return Result.success(backupService.listBackups());
    }

    @PostMapping
    @Operation(summary = "手动备份")
    public Result<Map<String, Object>> createBackup() {
        return Result.success(backupService.createBackup());
    }

    @PostMapping("/restore")
    @Operation(summary = "恢复数据")
    public Result<Void> restore(@RequestBody Map<String, String> body) {
        backupService.restore(body.get("fileName"));
        return Result.success();
    }
}
