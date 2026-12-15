package com.jiangjiajun.wisecut.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

    /**
     * 按 id 查项目并校验归属。
     * 查不到抛 40002，不是本人的抛 40003。
     */
    private Project requireOwnedProject(Long userId, Long projectId) {
        // 1：按 id 查（提示：projectMapper.selectById）
        Project project = projectMapper.selectById(projectId);
        // 2：查不到 → throw new BusinessException(40002, "项目不存在：" + projectId)
        if (project == null) {
            throw new BusinessException(40002, "项目不存在：" + projectId);
        }
        // 3：project.getUserId() 和 userId 不等 → throw new BusinessException(40003, "无权操作：" + projectId)
        if (!project.getUserId().equals(userId)) {
            throw new BusinessException(40003, "无权操作：" + projectId);
        }
        // 4：返回这个 project
        return project;
    }

    /**
     * 校验名字在某个用户名下是否还可用。
     * excludeId 不为 null 时排除该 id 自己（重命名时用）；为 null 时不排除（创建时用）。
     */
    private void assertNameAvailable(Long userId, String name, Long excludeId) {
        // 1：组 wrapper：eq userId、eq name
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        wrapper.eq(Project::getName, name);
        // 2：如果 excludeId != null，加 .ne(Project::getId, excludeId)
        if (excludeId != null) {
            wrapper.ne(Project::getId, excludeId);
        }
        // 3：selectCount > 0 → throw new BusinessException(40001, "项目名已存在：" + name)
        if (projectMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(40001, "项目名已存在：" + name);
        }
    }


    public ProjectService(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    // 创建项目
    @Transactional(rollbackFor = Exception.class)
    public Project create(Long userId, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new BusinessException(40004, "项目名不能为空");
        }

        assertNameAvailable(userId, name, null); //传递null，创建的时候不用排除任何人

        Project project = new Project();
        project.setUserId(userId);
        project.setName(name);
        project.setDescription(description);
        project.setStatus("DRAFT");
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());

        projectMapper.insert(project);

        //throw new RuntimeException("故意失败（对照组：无事务）");

        return project;

    }

    // 详情查询某个项目
    @Transactional(readOnly = true)
    public Project detail(Long userId, Long projectId) {
        // 只有一行 —— 调用第 1 步抽出来的私有方法
        return requireOwnedProject(userId, projectId);
    }

    // 查询某个用户的所有项目列表
    @Transactional(readOnly = true)
    public List<Project> listByUser(Long userId) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        wrapper.orderByDesc(Project::getUpdatedAt);
        return projectMapper.selectList(wrapper);
    }

    // 删除项目
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long projectId) {
        //  1：先确认存在 + 是本人的（复用第 1 步的私有方法）
        Project project = requireOwnedProject(userId, projectId);
        //  2：调 projectMapper.deleteById(...)
        projectMapper.deleteById(project.getId());
    }

    // 重命名项目
    @Transactional(rollbackFor = Exception.class)
    public Project rename(Long userId, Long projectId, String newName) {
        Project project = requireOwnedProject(userId, projectId);
        // 新名字为空 → throw "项目名不能为空"
        if (newName == null || newName.isBlank()) {
            throw new BusinessException(40004, "项目名不能为空");
        }
        //  新名字没变 → 直接返回
        if (project.getName().equals(newName)) {
            return project;
        }
        //  同名检查（可选，但建议加上，跟 create 一致）
        assertNameAvailable(userId, newName, projectId);
        //  改 name + updatedAt，调 updateById
        Project patch = new Project();           // ★ 只带要改的字段
        patch.setId(projectId);
        patch.setName(newName);
        patch.setUpdatedAt(LocalDateTime.now());
        projectMapper.updateById(patch);

        //  重新查一遍，返回完整的最新对象
        return projectMapper.selectById(projectId);
    }

    // 分页查询某个用户的项目列表
    @Transactional(readOnly = true)
    public Page<Project> pageByUser(Long userId, int page, int size, String keyword) {
        // 1：兜底 page 和 size（防止有人传负数或超大值）
        //    page < 1 → page = 1
        //    size < 1 → size = 20
        //    size > 100 → size = 100
        // 2：组 wrapper：
        //    eq(Project::getUserId, userId)
        //    keyword 不为 null 且 trim 后不为空 → like(Project::getName, keyword.trim())
        //    orderByDesc(Project::getUpdatedAt)
        // 3：return projectMapper.selectPage(new Page<>(page, size), wrapper);
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 20;
        }
        if (size > 100) {
            size = 100;
        }

        // 组 wrapper
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getUserId, userId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Project::getName, keyword.trim());
        }
        wrapper.orderByDesc(Project::getUpdatedAt);
        return projectMapper.selectPage(new Page<>(page, size), wrapper);
    }

}
