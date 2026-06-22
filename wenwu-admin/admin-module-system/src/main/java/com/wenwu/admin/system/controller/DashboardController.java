package com.wenwu.admin.system.controller;

import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "仪表盘", description = "系统概览和数据统计")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "获取系统概览统计")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> data = new HashMap<>();
        data.put("overview", dashboardService.getOverviewStats());
        data.put("categoryStats", dashboardService.getCategoryStats());
        data.put("monthlyTrend", dashboardService.getMonthlyTrend());
        data.put("activities", dashboardService.getLatestActivities());
        return Result.success(data);
    }
}
