package com.jiangjiajun.wisecut.controller;

import com.jiangjiajun.wisecut.common.ApiResponse;
import com.jiangjiajun.wisecut.dto.LoginRequest;
import com.jiangjiajun.wisecut.dto.LoginVO;
import com.jiangjiajun.wisecut.dto.RegisterRequest;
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
    public ApiResponse<LoginVO> register(@RequestBody RegisterRequest req) {
        authService.register(req.username(), req.password());
        return ApiResponse.success(authService.login(req.username(), req.password()));
    }


    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@RequestBody LoginRequest req) {
        LoginVO loginRes = authService.login(req.username(), req.password());
        return ApiResponse.success(loginRes);
    }

}
