package com.wenwu.admin.system.controller;

import com.wenwu.admin.common.model.dto.PageResult;
import com.wenwu.admin.common.model.dto.Result;
import com.wenwu.admin.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "用户列表")
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String role,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(userService.list(keyword, role, status, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "用户详情")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(userService.detail(id));
    }

    @PostMapping
    @Operation(summary = "新增用户")
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        Long id = userService.create(
                (String) body.get("username"),
                (String) body.get("password"),
                (String) body.get("realName"),
                (String) body.get("email"),
                body.get("roleId") != null ? ((Number) body.get("roleId")).longValue() : null);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑用户")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        userService.update(id,
                (String) body.get("realName"),
                (String) body.get("email"),
                body.get("roleId") != null ? ((Number) body.get("roleId")).longValue() : null,
                body.get("status") != null ? ((Number) body.get("status")).intValue() : null);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/password")
    @Operation(summary = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        userService.resetPassword(id, body.get("newPassword"));
        return Result.success();
    }
}
