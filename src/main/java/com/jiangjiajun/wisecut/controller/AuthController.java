package com.jiangjiajun.wisecut.controller;

import com.jiangjiajun.wisecut.common.ApiResponse;
import com.jiangjiajun.wisecut.dto.LoginRequest;
import com.jiangjiajun.wisecut.dto.LoginVO;
import com.jiangjiajun.wisecut.dto.RegisterRequest;
import com.jiangjiajun.wisecut.dto.UserVO;
import com.jiangjiajun.wisecut.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<UserVO> register(@RequestBody RegisterRequest req) {
        // 调 authService.register(req.username(), req.password())
        var user = authService.register(req.username(), req.password());
        // 用 UserVO.from(...) 转 VO，包 ApiResponse.success(...)
        return ApiResponse.success(UserVO.from(user));
    }

    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@RequestBody LoginRequest req) {
        LoginVO loginRes = authService.login(req.username(), req.password());
        return ApiResponse.success(loginRes);
    }

}
