package com.jiangjiajun.wisecut.config;

import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.service.ProjectService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ServiceCheck implements CommandLineRunner {

    private final ProjectService projectService;

    public ServiceCheck(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void run(String... args) {
        Project p = projectService.create(1L, "手把手测试项目", "验证 Service 能写库");
        System.out.println("=== 创建成功 id=" + p.getId() + " name=" + p.getName() + " ===");
    }
}
