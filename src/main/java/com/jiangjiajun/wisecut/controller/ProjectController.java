package com.jiangjiajun.wisecut.controller;

import com.jiangjiajun.wisecut.common.ApiResponse;
import com.jiangjiajun.wisecut.dto.CreateProjectRequest;
import com.jiangjiajun.wisecut.dto.PageVO;
import com.jiangjiajun.wisecut.dto.ProjectVO;
import com.jiangjiajun.wisecut.dto.RenameProjectRequest;
import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.service.ProjectService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ApiResponse<PageVO<ProjectVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal Long userId) {
        var result = projectService.pageByUser(userId, page, size, keyword);
        return ApiResponse.success(PageVO.from(result, ProjectVO::from));
    }

    @PostMapping
    public ApiResponse<ProjectVO> create(@RequestBody CreateProjectRequest req,
                                        @AuthenticationPrincipal Long userId) {
        Project project = projectService.create(userId, req.name(), req.description());
        return ApiResponse.success(ProjectVO.from(project));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectVO> detail(@PathVariable Long id,
                                         @AuthenticationPrincipal Long userId) {
        Project project = projectService.detail(userId, id);
        return ApiResponse.success(ProjectVO.from(project));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id,
                                    @AuthenticationPrincipal Long userId) {
        projectService.delete(userId, id);
        return ApiResponse.success();
    }

    @PatchMapping("/{id}/name")
    public ApiResponse<ProjectVO> rename(@PathVariable Long id,
                                         @AuthenticationPrincipal Long userId,
                                         @RequestBody RenameProjectRequest req) {
        Project project = projectService.rename(userId, id, req.name());
        return ApiResponse.success(ProjectVO.from(project));
    }

}
