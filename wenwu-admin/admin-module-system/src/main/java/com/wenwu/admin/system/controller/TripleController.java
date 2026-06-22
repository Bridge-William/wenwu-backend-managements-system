package com.wenwu.admin.system.controller;

import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.model.entity.PredicateEntity;
import com.wenwu.admin.system.service.TripleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "知识图谱")
@RestController
@RequestMapping("/api/admin/kg")
@RequiredArgsConstructor
public class TripleController {

    private final TripleService tripleService;

    @GetMapping("/triples")
    @Operation(summary = "查询文物的三元组")
    public Result<List<Map<String, Object>>> getTriples(
            @RequestParam Long artifactId) {
        return Result.success(tripleService.getTriplesByArtifact(artifactId));
    }

    @PostMapping("/triples")
    @Operation(summary = "新增三元组")
    public Result<Long> createTriple(@RequestBody Map<String, Object> body) {
        Long id = tripleService.createTriple(
                ((Number) body.get("artifactId")).longValue(),
                (String) body.get("predicateCode"),
                (String) body.get("objectValue"),
                (String) body.get("objectType"));
        return Result.success(id);
    }

    @DeleteMapping("/triples/{id}")
    @Operation(summary = "删除三元组")
    public Result<Void> deleteTriple(@PathVariable Long id) {
        tripleService.deleteTriple(id);
        return Result.success();
    }

    @GetMapping("/predicates")
    @Operation(summary = "谓词列表")
    public Result<List<PredicateEntity>> listPredicates() {
        return Result.success(tripleService.listPredicates());
    }
}
