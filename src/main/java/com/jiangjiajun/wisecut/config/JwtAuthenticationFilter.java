package com.jiangjiajun.wisecut.config;

import com.jiangjiajun.wisecut.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1：String header = request.getHeader("Authorization");
        //    没带 或 不是以 "Bearer " 开头 → 直接放行（后面交给 Security 判断）
        //    ★ 这里不要自己 return 401，白名单接口也要走这条路
        // 2：String token = header.substring(7);   // "Bearer " 正好 7 个字符
        // 3：try {
        //        Long userId = jwtService.parseUserId(token);
        //        var auth = new UsernamePasswordAuthenticationToken(userId, null, List.of());
        //        SecurityContextHolder.getContext().setAuthentication(auth);
        //    } catch (JwtException | IllegalArgumentException e) {
        //        SecurityContextHolder.clearContext();   // 无效/过期：不放身份，继续放行 → 后面会 401
        //    }
        // 4：filterChain.doFilter(request, response);
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Long userId = jwtService.parseUserId(token);
                var auth = new UsernamePasswordAuthenticationToken(userId, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext(); // 无效/过期：不放身份，继续放行 → 后面会 401
            }
        }                                
        filterChain.doFilter(request, response);
    }
}
