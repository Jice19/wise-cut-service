package com.jiangjiajun.wisecut.controller;

import com.jiangjiajun.wisecut.common.ApiResponse;
import com.jiangjiajun.wisecut.dto.CreateProjectRequest;
import com.jiangjiajun.wisecut.dto.PageVO;
import com.jiangjiajun.wisecut.dto.ProjectVO;
import com.jiangjiajun.wisecut.dto.RenameProjectRequest;
import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.service.ProjectService;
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
            @RequestParam Long userId) {
        // 调 projectService.pageByUser(userId, page, size, keyword)
        var result = projectService.pageByUser(userId, page, size, keyword);
        // 用 PageVO.from(result, ProjectVO::from) 转好，包进 ApiResponse.success(...)
        return ApiResponse.success(PageVO.from(result, ProjectVO::from));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectVO> detail(@PathVariable Long id, @RequestParam Long userId) {
        //  1：调 projectService.detail(...)
        Project project = projectService.detail(userId, id);
        //  2：把拿到的 Project 用 ProjectVO.from(...) 转成 VO，套上 ApiResponse.success(...)
        return ApiResponse.success(ProjectVO.from(project));
    }


    @PostMapping
    public ApiResponse<ProjectVO> create(@RequestBody CreateProjectRequest req) {
        Project project = projectService.create(req.userId(), req.name(), req.description());
        return ApiResponse.success(ProjectVO.from(project));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, @RequestParam Long userId) {
        // 调用 service对应方法，然后 return ApiResponse.success();
        projectService.delete(userId, id);
        return ApiResponse.success();
    }

    @PatchMapping("/{id}/name")
    public ApiResponse<ProjectVO> rename(@PathVariable Long id, @RequestParam Long userId, @RequestBody RenameProjectRequest req) {
        //  projectService.rename(userId, id, req.name())
        Project project = projectService.rename(userId, id, req.name());
        //  返回的 Project 用 ProjectVO.from 转一下，包进 ApiResponse.success
        return ApiResponse.success(ProjectVO.from(project));
    }


}
