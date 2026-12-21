package com.jiangjiajun.wisecut.controller;

import com.jiangjiajun.wisecut.common.ApiResponse;
import com.jiangjiajun.wisecut.dto.PageVO;
import com.jiangjiajun.wisecut.dto.ProjectVO;
import com.jiangjiajun.wisecut.dto.UpdateUserStatusRequest;
import com.jiangjiajun.wisecut.dto.UserVO;
import com.jiangjiajun.wisecut.entity.SysUser;
import com.jiangjiajun.wisecut.service.AdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ApiResponse<PageVO<UserVO>> users(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = adminService.pageUsers(page, size);
        return ApiResponse.success(PageVO.from(result, UserVO::from));
    }

    @PatchMapping("/users/{id}/status")
    public ApiResponse<UserVO> updateStatus(@PathVariable Long id,
                                            @RequestBody UpdateUserStatusRequest req) {
        SysUser user = adminService.updateUserStatus(id, req.status());
        return ApiResponse.success(UserVO.from(user));
    }

    @GetMapping("/projects")
    public ApiResponse<PageVO<ProjectVO>> projects(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        var result = adminService.pageAllProjects(page, size, keyword);
        return ApiResponse.success(PageVO.from(result, ProjectVO::from));
    }
}
