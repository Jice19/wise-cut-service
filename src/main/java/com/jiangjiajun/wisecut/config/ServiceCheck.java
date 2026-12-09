package com.jiangjiajun.wisecut.config;

import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.service.ProjectService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("debug")        // ← 只有激活 debug profile 时才创建这个 Bean
public class ServiceCheck implements CommandLineRunner {

    private static final String TEST_NAME = "调试-" + System.currentTimeMillis();

    private final ProjectService projectService;

    public ServiceCheck(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void run(String... args) {
        Project p = projectService.create(1L, TEST_NAME, "调试用");
        System.out.println("=== 创建成功 id=" + p.getId() + " name=" + p.getName() + " ===");
    }
}
