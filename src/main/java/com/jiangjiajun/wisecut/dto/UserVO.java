package com.jiangjiajun.wisecut.dto;

import com.jiangjiajun.wisecut.entity.SysUser;
import java.time.LocalDateTime;

public record UserVO(Long id, String username, Integer status, LocalDateTime createdAt) {
    public static UserVO from(SysUser u) {
        // new UserVO(...) 四个字段。想清楚：为什么这里绝对不能放 passwordHash
        return new UserVO(u.getId(), u.getUsername(), u.getStatus(), u.getCreatedAt());
    }
}
