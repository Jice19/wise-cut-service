package com.jiangjiajun.wisecut.config;

import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.mapper.ProjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectQueryCheck implements CommandLineRunner {

    private final ProjectMapper projectMapper;

    public ProjectQueryCheck(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    @Override
    public void run(String... args) {
        List<Project> projects = projectMapper.selectList(null);
        System.out.println("共查询到 " + projects.size() + " 条项目");
        projects.forEach(p ->
                System.out.println("  id=" + p.getId() + ", name=" + p.getName() + ", status=" + p.getStatus())
        );
    }
}
