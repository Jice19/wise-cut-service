package com.jiangjiajun.wisecut.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangjiajun.wisecut.dto.LoginVO;
import com.jiangjiajun.wisecut.dto.UserVO;
import com.jiangjiajun.wisecut.entity.SysRole;
import com.jiangjiajun.wisecut.entity.SysUser;
import com.jiangjiajun.wisecut.entity.SysUserRole;
import com.jiangjiajun.wisecut.exception.BusinessException;
import com.jiangjiajun.wisecut.mapper.SysRoleMapper;
import com.jiangjiajun.wisecut.mapper.SysUserMapper;
import com.jiangjiajun.wisecut.mapper.SysUserRoleMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;

    public AuthService(SysUserMapper userMapper,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       SysRoleMapper roleMapper,
                       SysUserRoleMapper userRoleMapper) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public SysUser register(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(10001, "用户名和密码不能为空");
        }
        if (username.length() < 3 || username.length() > 50) {
            throw new BusinessException(10001, "用户名长度必须在3~50之间");
        }
        if (password.length() < 6 || password.length() > 32) {
            throw new BusinessException(10001, "密码长度必须在6~32之间");
        }

        // 重名检查
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException(20001, "用户名已存在");
        }

        // 密码加密
        String hash = passwordEncoder.encode(password);

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPasswordHash(hash);
        user.setStatus(1);
        userMapper.insert(user);

        // 给新用户默认 USER 角色
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, "USER"));
        if (role == null) {
            throw new IllegalStateException("角色数据缺失：USER");
        }
        SysUserRole link = new SysUserRole();
        link.setUserId(user.getId());
        link.setRoleId(role.getId());
        userRoleMapper.insert(link);

        return userMapper.selectById(user.getId());
    }

    @Transactional(readOnly = true)
    public LoginVO login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(10001, "用户名和密码不能为空");
        }
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(queryWrapper);
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException(20002, "用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(20003, "账号已被禁用");
        }
        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        String token = jwtService.generateToken(user.getId(), user.getUsername(), roles);
        return new LoginVO(token, UserVO.from(user));
    }
}
