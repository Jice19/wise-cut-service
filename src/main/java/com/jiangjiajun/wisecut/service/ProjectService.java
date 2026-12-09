package com.jiangjiajun.wisecut.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.mapper.ProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ProjectService {

    private final ProjectMapper projectMapper;

    public ProjectService(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Project create(Long userId, String name, String description) {

        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        wrapper.eq(Project::getName, name);

        Long count = projectMapper.selectCount(wrapper);

        if (count > 0) {
            throw new RuntimeException("项目名已存在：" + name);
        }

        Project project = new Project();
        project.setUserId(userId);
        project.setName(name);
        project.setDescription(description);
        project.setStatus("DRAFT");
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());

        projectMapper.insert(project);

//        throw new RuntimeException("故意失败（对照组：无事务）");

        return project;

    }
}
