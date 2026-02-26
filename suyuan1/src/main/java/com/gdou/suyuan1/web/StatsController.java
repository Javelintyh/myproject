package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.mapper.StatsMapper;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@Tag(name = "注册统计", description = "节点企业注册统计数据")
public class StatsController {

    private final StatsMapper statsMapper;

    public StatsController(StatsMapper statsMapper) {
        this.statsMapper = statsMapper;
    }

    @GetMapping("/overview")
    @Operation(summary = "统计总览")
    public ResponseEntity<ApiResponse<?>> overview(@RequestParam(defaultValue = "12") int months, HttpSession session) {
        // 验证管理员权限
        Object adminLogin = session.getAttribute("ADMIN_LOGIN");
        if (adminLogin == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "需要管理员权限"));
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("byProvince", statsMapper.countByProv());
        data.put("byType", statsMapper.countByType());
        data.put("monthly", statsMapper.countMonthly(months));
        return ResponseEntity.ok(ApiResponse.success(data));
    }
}



