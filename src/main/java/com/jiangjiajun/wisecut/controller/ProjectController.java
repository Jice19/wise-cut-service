package com.jiangjiajun.wisecut.controller;

import com.jiangjiajun.wisecut.dto.CreateProjectRequest;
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
    public List<Project> list(@RequestParam Long userId) {
        return projectService.listByUser(userId);
    }

    @PostMapping
    public Project create(@RequestBody CreateProjectRequest req) {
        return projectService.create(req.userId(), req.name(), req.description());
    }
}
