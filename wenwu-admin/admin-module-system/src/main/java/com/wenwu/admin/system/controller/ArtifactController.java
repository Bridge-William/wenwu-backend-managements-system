package com.wenwu.admin.system.controller;

import com.wenwu.admin.common.model.dto.PageResult;
import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.model.dto.ArtifactCreateRequest;
import com.wenwu.admin.system.model.dto.ArtifactQueryRequest;
import com.wenwu.admin.system.model.dto.ArtifactUpdateRequest;
import com.wenwu.admin.system.model.vo.ArtifactDetailVO;
import com.wenwu.admin.system.model.vo.ArtifactListItemVO;
import com.wenwu.admin.system.service.ArtifactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "文物管理", description = "文物数据 CRUD")
@RestController
@RequestMapping("/api/admin/artifacts")
@RequiredArgsConstructor
public class ArtifactController {

    private final ArtifactService artifactService;

    @GetMapping
    @Operation(summary = "分页查询文物列表")
    public Result<PageResult<ArtifactListItemVO>> list(
            ArtifactQueryRequest queryRequest) {
        PageResult<ArtifactListItemVO> page = artifactService.list(queryRequest);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取文物详情")
    public Result<ArtifactDetailVO> detail(@PathVariable Long id) {
        ArtifactDetailVO detail = artifactService.detail(id);
        return Result.success(detail);
    }

    @PostMapping
    @Operation(summary = "新增文物")
    public Result<Long> create(@Valid ArtifactCreateRequest request) {
        Long id = artifactService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新文物信息")
    public Result<Void> update(
            @PathVariable Long id,
            @Valid ArtifactUpdateRequest request) {
        artifactService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除文物（逻辑删除）")
    public Result<Void> delete(@PathVariable Long id) {
        artifactService.delete(id);
        return Result.success();
    }
}
