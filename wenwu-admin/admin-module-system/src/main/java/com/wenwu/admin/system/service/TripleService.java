package com.wenwu.admin.system.service;

import com.wenwu.admin.common.aop.OperationLog;
import com.wenwu.admin.common.enums.OperationType;
import com.wenwu.admin.common.exception.NotFoundException;
import com.wenwu.admin.system.model.entity.PredicateEntity;
import com.wenwu.admin.system.model.entity.TripleEntity;
import com.wenwu.admin.system.repository.TripleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class TripleService {

    private final TripleRepository tripleRepository;

    public List<Map<String, Object>> getTriplesByArtifact(Long artifactId) {
        return tripleRepository.findByArtifactIdOrderByCreatedAtAsc(artifactId)
                .stream().map(t -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", t.getId());
                    m.put("predicateCode", t.getPredicateCode());
                    m.put("objectType", t.getObjectType());
                    if ("entity".equals(t.getObjectType())) {
                        m.put("objectValue", t.getObjectEntityId() != null ?
                                "实体#" + t.getObjectEntityId() : null);
                    } else {
                        m.put("objectValue", t.getObjectLiteralValue());
                    }
                    m.put("syncStatus", t.getSyncStatus());
                    return m;
                }).collect(Collectors.toList());
    }

    @OperationLog(value = "新增三元组", type = OperationType.CREATE)
    public Long createTriple(Long artifactId, String predicateCode,
                             String objectValue, String objectType) {
        TripleEntity t = new TripleEntity();
        t.setArtifactId(artifactId);
        t.setSubjectEntityId(artifactId);
        t.setSubjectType("Artifact");
        t.setPredicateCode(predicateCode);
        t.setObjectType(objectType != null ? objectType : "literal");
        if ("entity".equals(t.getObjectType())) {
            t.setObjectEntityId(Long.parseLong(objectValue));
        } else {
            t.setObjectLiteralValue(objectValue);
        }
        tripleRepository.save(t);
        return t.getId();
    }

    @OperationLog(value = "删除三元组", type = OperationType.DELETE)
    public void deleteTriple(Long id) {
        tripleRepository.deleteById(id);
    }

    public List<PredicateEntity> listPredicates() {
        // 简化：返回硬编码谓词列表，后续可改为从 kg_predicate 表查询
        return List.of(
            createPredicate(1L, "收藏于", "collected_at"),
            createPredicate(2L, "属于朝代", "belongs_to_dynasty"),
            createPredicate(3L, "创作于", "created_by"),
            createPredicate(4L, "材质为", "made_of"),
            createPredicate(5L, "类型为", "categorized_as"));
    }

    private PredicateEntity createPredicate(Long id, String name, String code) {
        PredicateEntity p = new PredicateEntity();
        p.setId(id);
        p.setName(name);
        p.setCode(code);
        return p;
    }
}
