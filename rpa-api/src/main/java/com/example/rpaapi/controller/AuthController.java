package com.example.rpaapi.controller;

import com.example.rpacommon.dto.login.LoginRequest;
import com.example.rpacommon.vo.login.LoginResponse;
import com.example.rpacommon.response.Result;
import com.example.rpacore.service.TokenService;
import com.example.rpacore.service.UserLoginService;
import com.example.rpacore.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserLoginService userService;
    private final TokenService tokenService;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        // 1. 创建认证令牌
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());

        // 2. 执行认证（会调用 UserDetailsService.loadUserByUsername 和 PasswordEncoder 比对密码）
        Authentication authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. 认证成功，生成 JWT
        String token = jwtUtils.generateToken(request.getUsername());
        
        // 4. 将token存储到Redis
        tokenService.saveToken(request.getUsername(), token, jwtExpiration);
        
        // 5. 构建登录响应
        LoginResponse response = userService.Login(request);
        response.setToken(token);
        response.setTokenType("Bearer");

        // 6. 返回信息
        return Result.success(response, "登录成功");
    }

    /**
     * 登出
     * @return
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getName() != null) {
            tokenService.removeToken(authentication.getName());
        }
        SecurityContextHolder.clearContext();
        return Result.success("登出成功");
    }
}