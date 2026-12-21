package com.jiangjiajun.wisecut.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangjiajun.wisecut.dto.LoginVO;
import com.jiangjiajun.wisecut.dto.UserVO;
import com.jiangjiajun.wisecut.entity.SysUser;
import com.jiangjiajun.wisecut.exception.BusinessException;
import com.jiangjiajun.wisecut.mapper.SysUserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(SysUserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(rollbackFor = Exception.class)
    public SysUser register(String username, String password) {
        // 1：参数校验（手写 if）：
        //    username / password 为 null 或 isBlank → throw new BusinessException(10001, "用户名和密码不能为空")
        //    username 长度 3~50，password 长度 6~32 → 不满足 throw BusinessException(10001, "...")
        // 2：重名检查：LambdaQueryWrapper eq(SysUser::getUsername, username)，selectCount > 0
        //    → throw new BusinessException(20001, "用户名已存在")
        // 3：String hash = passwordEncoder.encode(password);
        // 4：new SysUser()，setUsername、setPasswordHash(hash)、setStatus(1)
        //    不要 setCreatedAt / setUpdatedAt —— 数据库 DEFAULT CURRENT_TIMESTAMP 负责
        // 5：userMapper.insert(user);
        // 6：return userMapper.selectById(user.getId());  // 再查一次拿数据库填好的时间
        if(username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(10001, "用户名和密码不能为空");
        }
        if(username.length() < 3 || username.length() > 50) {
            throw new BusinessException(10001, "用户名长度必须在3~50之间");
        }
        if(password.length() < 6 || password.length() > 32) {
            throw new BusinessException(10001, "密码长度必须在6~32之间");
        }

        // 重名检查
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        long count = userMapper.selectCount(queryWrapper);
        if(count > 0) {
            throw new BusinessException(20001, "用户名已存在"); 
        }
        
        // 密码加密
        String hash = passwordEncoder.encode(password);

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPasswordHash(hash);
        user.setStatus(1); // 默认启用状态
        userMapper.insert(user);
        return userMapper.selectById(user.getId());
    }

    @Transactional(readOnly = true)
    public LoginVO login(String username, String password) {
        // 1：username / password 为 null 或 isBlank → throw new BusinessException(10001, "用户名和密码不能为空")
        // 2：组 wrapper：eq(SysUser::getUsername, username)，userMapper.selectOne(wrapper)
        // 3：user == null → throw new BusinessException(20002, "用户名或密码错误")
        //    ★ 用户不存在和密码错误用同一句提示，防止别人枚举哪些用户名存在
        // 4：!passwordEncoder.matches(password, user.getPasswordHash())
        //    → throw new BusinessException(20002, "用户名或密码错误")
        // 5：user.getStatus() == 0 → throw new BusinessException(20003, "账号已被禁用")
        // 6：String token = jwtService.generateToken(user.getId(), user.getUsername());
        // 7：return new LoginVO(token, UserVO.from(user));
        if(username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(10001, "用户名和密码不能为空");
        }
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(queryWrapper);
        if(user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException(20002, "用户名或密码错误");
        }
        if(user.getStatus() == 0) {
            throw new BusinessException(20003, "账号已被禁用");
        }
        String token = jwtService.generateToken(user.getId(), user.getUsername());
        return new LoginVO(token, UserVO.from(user));
    }

}
