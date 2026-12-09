package com.jiangjiajun.wisecut.controller;

import com.jiangjiajun.wisecut.common.ApiResponse;
import com.jiangjiajun.wisecut.dto.CreateProjectRequest;
import com.jiangjiajun.wisecut.dto.ProjectVO;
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
    public ApiResponse<List<ProjectVO>> list(@RequestParam Long userId) {
        List<ProjectVO> list = projectService.listByUser(userId).stream()
                .map(ProjectVO::from)
                .toList();
        return ApiResponse.success(list);
    }

    @PostMapping
    public ApiResponse<ProjectVO> create(@RequestBody CreateProjectRequest req) {
        Project project = projectService.create(req.userId(), req.name(), req.description());
        return ApiResponse.success(ProjectVO.from(project));
    }


}
