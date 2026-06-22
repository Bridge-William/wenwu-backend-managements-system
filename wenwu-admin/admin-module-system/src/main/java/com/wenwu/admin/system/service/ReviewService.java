package com.wenwu.admin.system.service;

import com.wenwu.admin.common.aop.OperationLog;
import com.wenwu.admin.common.context.CurrentUserHolder;
import com.wenwu.admin.common.enums.OperationType;
import com.wenwu.admin.common.exception.BizException;
import com.wenwu.admin.common.exception.NotFoundException;
import com.wenwu.admin.system.model.entity.ArtifactEntity;
import com.wenwu.admin.system.repository.ArtifactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class ReviewService {

    private final ArtifactRepository artifactRepository;

    public Map<String, Object> listPending(int page, int size) {
        PageRequest pr = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ArtifactEntity> p = artifactRepository.findAll((root, query, cb) ->
                cb.and(cb.equal(root.get("status"), "pending"), cb.equal(root.get("deleted"), 0)), pr);

        var list = p.getContent().stream().map(a -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("name", a.getName());
            m.put("category", a.getCategory());
            m.put("createdAt", a.getCreatedAt());
            m.put("createdBy", a.getCreatedBy());
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", p.getTotalElements());
        result.put("page", page);
        result.put("size", size);
        result.put("records", list);
        return result;
    }

    @OperationLog(value = "审核通过", type = OperationType.UPDATE)
    public void approve(Long artifactId) {
        ArtifactEntity a = artifactRepository.findById(artifactId)
                .orElseThrow(() -> new NotFoundException("文物不存在"));
        if (!"pending".equals(a.getStatus())) {
            throw new BizException("该文物不在待审核状态");
        }
        if (a.getCreatedBy() != null && a.getCreatedBy().equals(CurrentUserHolder.getUserId())) {
            throw new BizException("不能审核自己提交的数据");
        }
        a.setStatus("published");
        a.setReviewedBy(CurrentUserHolder.getUserId());
        a.setReviewedAt(LocalDateTime.now());
        artifactRepository.save(a);
        log.info("审核通过: artifactId={}, reviewer={}", artifactId, CurrentUserHolder.getUsername());
    }

    @OperationLog(value = "审核驳回", type = OperationType.UPDATE)
    public void reject(Long artifactId, String reason) {
        ArtifactEntity a = artifactRepository.findById(artifactId)
                .orElseThrow(() -> new NotFoundException("文物不存在"));
        if (!"pending".equals(a.getStatus())) {
            throw new BizException("该文物不在待审核状态");
        }
        if (a.getCreatedBy() != null && a.getCreatedBy().equals(CurrentUserHolder.getUserId())) {
            throw new BizException("不能审核自己提交的数据");
        }
        a.setStatus("rejected");
        a.setReviewedBy(CurrentUserHolder.getUserId());
        a.setReviewedAt(LocalDateTime.now());
        artifactRepository.save(a);
        log.info("审核驳回: artifactId={}, reason={}, reviewer={}",
                artifactId, reason, CurrentUserHolder.getUsername());
    }
}
