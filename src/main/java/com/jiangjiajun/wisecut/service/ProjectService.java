package com.jiangjiajun.wisecut.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.exception.BusinessException;
import com.jiangjiajun.wisecut.mapper.ProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectMapper projectMapper;

    public ProjectService(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Project create(Long userId, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new BusinessException(40004, "项目名不能为空");
        }

        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        wrapper.eq(Project::getName, name);

        Long count = projectMapper.selectCount(wrapper);

        if (count > 0) {
            throw new BusinessException(40001, "项目名已存在：" + name);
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

    @Transactional(readOnly = true)
    public List<Project> listByUser(Long userId) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        wrapper.orderByDesc(Project::getUpdatedAt);
        return projectMapper.selectList(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public Project rename(Long userId, Long projectId, String newName) {
        // 1. 按 id 查出来
        Project project = projectMapper.selectById(projectId);
        // 2. 查不到 → throw "项目不存在"
        if (project == null) {
            throw new BusinessException(40002, "项目不存在：" + projectId);
        }
        // 3. project.getUserId() 和 userId 不等 → throw "无权操作"
        if (!project.getUserId().equals(userId)) {
            throw new BusinessException(40003, "无权操作：" + projectId);
        }
        // 3.5. 新名字为空 → throw "项目名不能为空"
        if (newName == null || newName.isBlank()) {
            throw new BusinessException(40004, "项目名不能为空");
        }
        // 3.6. 新名字没变 → 直接返回
        if (project.getName().equals(newName)) {
            return project;
        }
        // 4. 同名检查（可选，但建议加上，跟 create 一致）
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        wrapper.eq(Project::getName, newName);
        wrapper.ne(Project::getId, projectId);   // ★ 排除自己，排除同名
        Long count = projectMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(40001, "项目名已存在：" + newName);
        }
        // 5. 改 name + updatedAt，调 updateById
        Project patch = new Project();           // ★ 只带要改的字段
        patch.setId(projectId);
        patch.setName(newName);
        patch.setUpdatedAt(LocalDateTime.now());
        projectMapper.updateById(patch);

        // 6. 重新查一遍，返回完整的最新对象
        return projectMapper.selectById(projectId);
    }
}
