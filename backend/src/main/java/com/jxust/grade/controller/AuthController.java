package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.dto.AuthDto;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.vo.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 认证接口：登录、当前用户信息、修改密码、修改资料
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody AuthDto.Login req) {
        return Result.ok("登录成功", authService.login(req));
    }

    @GetMapping("/info")
    public Result<UserInfoVO> info() {
        return Result.ok(authService.getInfo(UserContext.get().getUserId()));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody AuthDto.ChangePassword req) {
        authService.changePassword(UserContext.get().getUserId(), req);
        return Result.ok("密码修改成功，请重新登录", null);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody AuthDto.UpdateProfile req) {
        authService.updateProfile(UserContext.get().getUserId(), req);
        return Result.ok("个人资料已更新", null);
    }
}