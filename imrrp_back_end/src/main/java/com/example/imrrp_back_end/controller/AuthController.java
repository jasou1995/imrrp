package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.common.ResultCode;
import com.example.imrrp_back_end.dto.AdminInfoDTO;
import com.example.imrrp_back_end.dto.AdminLoginDTO;
import com.example.imrrp_back_end.dto.AdminLoginResponseDTO;
import com.example.imrrp_back_end.dto.LoginDTO;
import com.example.imrrp_back_end.dto.LoginResponseDTO;
import com.example.imrrp_back_end.dto.RegisterDTO;
import com.example.imrrp_back_end.dto.UserInfoDTO;
import com.example.imrrp_back_end.entity.Admin;
import com.example.imrrp_back_end.service.AdminService;
import com.example.imrrp_back_end.service.AuthService;
import com.example.imrrp_back_end.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器（用户和管理员统一认证）
 * 
 * @author YMJ
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AdminService adminService;
    
    /**
     * 用户登录
     * 
     * @param loginDTO 登录DTO
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<LoginResponseDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {

            LoginResponseDTO response = authService.login(loginDTO);
            return Result.success("登录成功", response);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            return Result.fail(ResultCode.FAIL);
        }
    }
    
    /**
     * 用户注册
     * 
     * @param registerDTO 注册DTO
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<UserInfoDTO> register(@Valid @RequestBody RegisterDTO registerDTO) {
        try {
            UserInfoDTO userInfo = userService.register(registerDTO);
            return Result.success("注册成功", userInfo);
        } catch (RuntimeException e) {
            String message = e.getMessage();
            if (message.contains("用户名已存在")) {
                return Result.fail(ResultCode.USERNAME_EXISTS);
            } else if (message.contains("手机号已被注册")) {
                return Result.fail(ResultCode.CONTACT_EXISTS);
            } else if (message.contains("密码不一致")) {
                return Result.fail(ResultCode.PARAM_ERROR.getCode(), message);
            } else if (message.contains("资质证书")) {
                return Result.fail(ResultCode.PARAM_ERROR.getCode(), message);
            }
            return Result.fail(message);
        } catch (Exception e) {
            return Result.fail(ResultCode.FAIL);
        }
    }
    
    /**
     * 用户登出
     * 
     * @param request HTTP请求
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        try {
            String token = getTokenFromRequest(request);
            if (token != null) {
                authService.logout(token);
            }
            return Result.success("登出成功");
        } catch (Exception e) {
            return Result.fail(ResultCode.FAIL);
        }
    }
    
    /**
     * 管理员登录
     * 
     * @param loginDTO 管理员登录DTO
     * @param request HTTP请求
     * @return 登录结果
     */
    @PostMapping("/admin/login")
    public Result<AdminLoginResponseDTO> adminLogin(@Valid @RequestBody AdminLoginDTO loginDTO, HttpServletRequest request) {
        try {
            AdminLoginResponseDTO response = authService.adminLogin(loginDTO);
            return Result.success("登录成功", response);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            return Result.fail(ResultCode.FAIL);
        }
    }
    
    /**
     * 管理员登出
     * 
     * @param request HTTP请求
     * @return 登出结果
     */
    @PostMapping("/admin/logout")
    public Result<String> adminLogout(HttpServletRequest request) {
        try {
            String token = getTokenFromRequest(request);
            if (token != null) {
                authService.adminLogout(token);
            }
            return Result.success("登出成功");
        } catch (Exception e) {
            return Result.fail(ResultCode.FAIL);
        }
    }
    
    /**
     * 获取当前管理员信息
     * 
     * @param request HTTP请求
     * @return 管理员信息
     */
    @GetMapping("/admin/me")
    public Result<AdminInfoDTO> getCurrentAdmin(HttpServletRequest request) {
        try {
            String token = getTokenFromRequest(request);
            if (token == null) {
                return Result.fail(ResultCode.UNAUTHORIZED);
            }
            
            Long adminId = authService.validateAdminToken(token);
            if (adminId == null) {
                return Result.fail(ResultCode.TOKEN_INVALID);
            }
            
            // 从数据库获取管理员信息
            Admin admin = adminService.getById(adminId);
            if (admin == null) {
                return Result.fail(ResultCode.NOT_FOUND);
            }
            
            AdminInfoDTO adminInfo = adminService.convertToAdminInfoDTO(admin);
            return Result.success(adminInfo);
        } catch (Exception e) {
            return Result.fail(ResultCode.FAIL);
        }
    }
    
    /**
     * 获取当前用户信息
     * 
     * @param request HTTP请求
     * @return 用户信息
     */
    @GetMapping("/me")
    public Result<UserInfoDTO> getCurrentUser(HttpServletRequest request) {
        try {
            String token = getTokenFromRequest(request);
            if (token == null) {
                return Result.fail(ResultCode.UNAUTHORIZED);
            }
            
            Long userId = authService.validateToken(token);
            if (userId == null) {
                return Result.fail(ResultCode.TOKEN_INVALID);
            }
            
            // 从数据库获取用户信息
            var user = userService.getById(userId);
            if (user == null) {
                return Result.fail(ResultCode.NOT_FOUND);
            }
            
            UserInfoDTO userInfo = userService.convertToUserInfoDTO(user);
            return Result.success(userInfo);
        } catch (Exception e) {
            return Result.fail(ResultCode.FAIL);
        }
    }
    

    
    /**
     * 从请求中获取Token
     * 
     * @param request HTTP请求
     * @return Token字符串
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return request.getParameter("token");
    }
}




