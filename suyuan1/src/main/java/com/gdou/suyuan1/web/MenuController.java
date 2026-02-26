package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.entity.NodeInfo;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/menu")
@Tag(name = "菜单", description = "主体功能菜单与企业信息")
public class MenuController {

    @GetMapping
    @Operation(summary = "主菜单")
    public ResponseEntity<ApiResponse<?>> menu(HttpSession session) {
        return mainMenu(session);
    }
    
    @GetMapping("/main")
    @Operation(summary = "主菜单")
    public ResponseEntity<ApiResponse<?>> mainMenu(HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", node.getName());
        profile.put("type", node.getType());
        data.put("profile", profile);

        List<Map<String, Object>> menus = new ArrayList<>();
        // 1养殖 2屠宰 3批发 4零售
        if (node.getType() == 1) {
            // 养殖企业
            menus.add(item("新建产品批号", "/farm/batch/new"));
            menus.add(item("产品批号管理", "/farm/batch/list"));
            menus.add(item("下游企业进场确认", "/downstream/confirm"));
        } else if (node.getType() == 2) {
            // 屠宰企业
            menus.add(item("新建产品批号", "/slau/batch/new"));
            menus.add(item("产品批号管理", "/slau/batch/list"));
            menus.add(item("下游企业进场确认", "/downstream/confirm"));
        } else if (node.getType() == 3) {
            // 批发商
            menus.add(item("新建产品批号", "/whol/batch/new"));
            menus.add(item("产品批号管理", "/whol/batch/list"));
            menus.add(item("下游企业进场确认", "/downstream/confirm"));
        } else if (node.getType() == 4) {
            // 零售商
            menus.add(item("新建产品批号", "/reta/batch/new"));
            menus.add(item("产品批号管理", "/reta/batch/list"));
        }
        menus.add(item("更新密码", "/password"));
        data.put("menus", menus);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    private Map<String, Object> item(String name, String path) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("path", path);
        return m;
    }
}

