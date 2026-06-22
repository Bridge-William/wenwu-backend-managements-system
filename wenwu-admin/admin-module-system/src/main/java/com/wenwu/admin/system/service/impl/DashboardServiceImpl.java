package com.wenwu.admin.system.service.impl;

import com.wenwu.admin.system.repository.DashboardRepository;
import com.wenwu.admin.system.repository.OperationLogRepository;
import com.wenwu.admin.system.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardRepository dashboardRepository;
    private final OperationLogRepository operationLogRepository;

    @Override
    public Map<String, Object> getOverviewStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        long total = dashboardRepository.countTotalArtifacts();
        long monthNew = dashboardRepository.countArtifactsSince(
                LocalDateTime.now().minusDays(30));

        // 待审核数
        List<Map<String, Object>> statusStats = dashboardRepository.countByStatus();
        long pendingReview = statusStats.stream()
                .filter(s -> "pending".equals(s.get("name")))
                .mapToLong(s -> ((Number) s.get("value")).longValue())
                .findFirst().orElse(0);

        stats.put("totalArtifacts", total);
        stats.put("monthlyNew", monthNew);
        stats.put("pendingReview", pendingReview);

        return stats;
    }

    @Override
    public List<Map<String, Object>> getCategoryStats() {
        return dashboardRepository.countByCategory();
    }

    @Override
    public List<Map<String, Object>> getMonthlyTrend() {
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);
        List<Map<String, Object>> dbResult =
                dashboardRepository.countByMonth(sixMonthsAgo);

        // 填充缺失月份（数据库中没有数据的月份补 0）
        Set<String> dbMonths = dbResult.stream()
                .map(m -> (String) m.get("month"))
                .collect(Collectors.toSet());

        List<Map<String, Object>> fullResult = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthDate = LocalDateTime.now().minusMonths(i);
            String monthKey = String.format("%d-%02d",
                    monthDate.getYear(), monthDate.getMonthValue());
            if (dbMonths.contains(monthKey)) {
                dbResult.stream()
                        .filter(m -> monthKey.equals(m.get("month")))
                        .findFirst().ifPresent(fullResult::add);
            } else {
                Map<String, Object> empty = new LinkedHashMap<>();
                empty.put("month", monthKey);
                empty.put("value", 0);
                fullResult.add(empty);
            }
        }
        return fullResult;
    }

    @Override
    public List<Map<String, Object>> getLatestActivities() {
        List<com.wenwu.admin.system.model.entity.OperationLogEntity> logs =
                operationLogRepository.findByCreatedAtAfterOrderByCreatedAtDesc(
                        LocalDateTime.now().minusHours(24));

        return logs.stream().map(log -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("time", log.getCreatedAt());
            item.put("operator", log.getOperatorName());
            item.put("type", log.getOperationType());
            item.put("target", log.getTargetName());
            item.put("result", log.getResult());
            return item;
        }).collect(Collectors.toList());
    }
}
