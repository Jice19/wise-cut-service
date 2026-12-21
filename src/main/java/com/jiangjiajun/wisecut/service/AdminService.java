package com.jiangjiajun.wisecut.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.entity.SysUser;
import com.jiangjiajun.wisecut.exception.BusinessException;
import com.jiangjiajun.wisecut.mapper.ProjectMapper;
import com.jiangjiajun.wisecut.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final SysUserMapper userMapper;
    private final ProjectMapper projectMapper;

    public AdminService(SysUserMapper userMapper, ProjectMapper projectMapper) {
        this.userMapper = userMapper;
        this.projectMapper = projectMapper;
    }

    @Transactional(readOnly = true)
    public Page<SysUser> pageUsers(int page, int size) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 20;
        }
        if (size > 100) {
            size = 100;
        }
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysUser::getId);
        return userMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Transactional(readOnly = true)
    public Page<Project> pageAllProjects(int page, int size, String keyword) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 20;
        }
        if (size > 100) {
            size = 100;
        }
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Project::getName, keyword.trim());
        }
        wrapper.orderByDesc(Project::getUpdatedAt);
        return projectMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public SysUser updateUserStatus(Long userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(10001, "状态只能是 0 或 1");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(20005, "用户不存在");
        }
        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setStatus(status);
        userMapper.updateById(patch);
        return userMapper.selectById(userId);
    }
}
