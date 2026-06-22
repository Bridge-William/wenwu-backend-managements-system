package com.wenwu.admin.system.service;

import com.wenwu.admin.common.model.dto.Result;

import java.util.List;
import java.util.Map;

public interface DashboardService {

    /**
     * 获取概览统计（文物总量、月增量、待审核数、管理员数）
     */
    Map<String, Object> getOverviewStats();

    /**
     * 获取文物类型占比（饼图数据）
     */
    List<Map<String, Object>> getCategoryStats();

    /**
     * 获取月度新增趋势（近6个月）
     */
    List<Map<String, Object>> getMonthlyTrend();

    /**
     * 获取最新动态（近24小时操作日志）
     */
    List<Map<String, Object>> getLatestActivities();
}
