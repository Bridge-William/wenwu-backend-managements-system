package com.wenwu.admin.system.controller;

import com.wenwu.admin.auth.model.entity.PermissionEntity;
import com.wenwu.admin.auth.model.entity.RoleEntity;
import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "角色权限管理")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/roles")
    @Operation(summary = "角色列表")
    public Result<List<RoleEntity>> listRoles() {
        return Result.success(roleService.listRoles());
    }

    @GetMapping("/permissions")
    @Operation(summary = "权限列表")
    public Result<List<PermissionEntity>> listPermissions() {
        return Result.success(roleService.listPermissions());
    }

    @PutMapping("/roles/{id}/permissions")
    @Operation(summary = "更新角色权限")
    public Result<Void> updateRolePermissions(
            @PathVariable Long id,
            @RequestBody Map<String, List<Long>> body) {
        roleService.updateRolePermissions(id, body.get("permissionIds"));
        return Result.success();
    }

    @PostMapping("/roles")
    @Operation(summary = "新增角色")
    public Result<RoleEntity> createRole(@RequestBody Map<String, String> body) {
        return Result.success(roleService.createRole(
                body.get("roleName"), body.get("roleCode"), body.get("description")));
    }

    @DeleteMapping("/roles/{id}")
    @Operation(summary = "删除角色")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }
}
