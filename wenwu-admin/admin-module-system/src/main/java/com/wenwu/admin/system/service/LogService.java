package com.wenwu.admin.system.service;

import com.wenwu.admin.system.model.entity.OperationLogEntity;
import com.wenwu.admin.system.repository.OperationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogService {

    private final OperationLogRepository operationLogRepository;

    public Map<String, Object> listOperations(int page, int size) {
        PageRequest pr = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OperationLogEntity> p = operationLogRepository.findAll(pr);

        var list = p.getContent().stream().map(log -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", log.getId());
            m.put("operatorName", log.getOperatorName());
            m.put("operationType", log.getOperationType());
            m.put("targetName", log.getTargetName());
            m.put("result", log.getResult());
            m.put("createdAt", log.getCreatedAt());
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", p.getTotalElements());
        result.put("page", page);
        result.put("size", size);
        result.put("records", list);
        return result;
    }
}
