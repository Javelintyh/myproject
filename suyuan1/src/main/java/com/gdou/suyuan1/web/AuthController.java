package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.dto.AuthDtos;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证", description = "登录/登出/修改密码")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "登录")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody @jakarta.validation.Valid AuthDtos.LoginRequest req, HttpSession session) {
        System.out.println("=== 企业登录请求 ===");
        System.out.println("接收到的企业编码: " + req.getCode());
        System.out.println("接收到的密码: " + req.getPassword());
        
        NodeInfo node = authService.login(req.getCode(), req.getPassword());
        
        if (node == null) {
            System.out.println("登录失败：找不到匹配的企业");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "编码或密码错误"));
        }
        
        System.out.println("登录成功：" + node.getName() + " (类型: " + node.getType() + ")");
        session.setAttribute("LOGIN_NODE", node);
        Map<String, Object> data = new HashMap<>();
        data.put("nodeId", node.getNodeId());
        data.put("name", node.getName());
        data.put("type", node.getType());
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @PostMapping("/logout")
    @Operation(summary = "登出")
    public ResponseEntity<ApiResponse<?>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/password")
    @Operation(summary = "修改密码")
    public ResponseEntity<ApiResponse<?>> updatePassword(@RequestBody @jakarta.validation.Valid AuthDtos.UpdatePasswordRequest req, HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录"));
        }
        boolean ok = authService.updatePassword(node.getNodeId(), req.getOldPassword(), req.getNewPassword());
        if (!ok) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, "原密码错误或用户不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}

