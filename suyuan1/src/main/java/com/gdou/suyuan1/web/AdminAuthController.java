package com.gdou.suyuan1.web;

import com.gdou.suyuan1.entity.Admin;
import com.gdou.suyuan1.mapper.AdminMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.common.ApiCode;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/api/admin/auth")
@Tag(name = "管理员认证", description = "管理员登录/登出")
public class AdminAuthController {

    private final AdminMapper adminMapper;

    public AdminAuthController(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @Schema(name = "AdminLoginRequest", description = "管理员登录请求")
    public static class AdminLoginRequest {
        @Schema(description = "管理员用户名", example = "sysadmin")
        public String username;
        @Schema(description = "管理员密码", example = "123456")
        public String password;
    }

    @PostMapping("/login")
    @Operation(summary = "管理员登录")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody AdminLoginRequest req, HttpSession session) {
        System.out.println("=== 管理员登录请求 ===");
        System.out.println("接收到的用户名: " + req.username);
        System.out.println("接收到的密码: " + req.password);
        
        // 简化：从所有管理员中过滤匹配（实际应提供按用户名查询Mapper）
        java.util.List<Admin> adminList = adminMapper.selectAll();
        System.out.println("数据库中的管理员数量: " + adminList.size());
        
        for (Admin a : adminList) {
            System.out.println("数据库管理员: " + a.getAdminName() + " / " + a.getAdminPassword());
            if (a.getAdminName().equals(req.username) && a.getAdminPassword().equals(req.password)) {
                session.setAttribute("ADMIN_LOGIN", a);
                Map<String, Object> data = new HashMap<>();
                data.put("adminId", a.getAdminId());
                data.put("adminName", a.getAdminName());
                System.out.println("登录成功！");
                return ResponseEntity.ok(ApiResponse.success(data));
            }
        }
        System.out.println("登录失败：账号或密码不匹配");
        return ResponseEntity.status(401).body(ApiResponse.error(ApiCode.UNAUTHORIZED.code(), "管理员账号或密码错误"));
    }

    @PostMapping("/logout")
    @Operation(summary = "管理员登出")
    public ResponseEntity<ApiResponse<?>> logout(HttpSession session) {
        session.removeAttribute("ADMIN_LOGIN");
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}


