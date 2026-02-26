package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.mapper.UnifiedBatchMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/batch/unified")
@Tag(name = "统一批号查询", description = "使用统一视图查询所有类型的批号")
public class UnifiedBatchController {

    private final UnifiedBatchMapper unifiedBatchMapper;

    public UnifiedBatchController(UnifiedBatchMapper unifiedBatchMapper) {
        this.unifiedBatchMapper = unifiedBatchMapper;
    }

    /**
     * 统一查询接口
     * @param batchType 批号类型: farm/slau/whol/reta
     * @param state 状态: 1/2/3
     * @param page 页码
     * @param size 每页数量
     * @param session 会话
     */
    @GetMapping("/list")
    @Operation(summary = "统一批号列表查询")
    public ResponseEntity<ApiResponse<?>> list(
            @RequestParam(required = false) String batchType,
            @RequestParam(required = false) Integer state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录"));
        }

        int offset = Math.max(page, 0) * Math.max(size, 1);
        
        // 查询当前登录企业的批号
        List<Map<String, Object>> items = unifiedBatchMapper.selectAllBatches(
            batchType, 
            node.getNodeId(), 
            state, 
            offset, 
            size
        );
        
        int total = unifiedBatchMapper.countAllBatches(
            batchType, 
            node.getNodeId(), 
            state
        );

        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", items);
        
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    /**
     * 管理员查询所有批号
     */
    @GetMapping("/admin/list")
    @Operation(summary = "管理员查询所有批号")
    public ResponseEntity<ApiResponse<?>> adminList(
            @RequestParam(required = false) String batchType,
            @RequestParam(required = false) Integer enterpriseId,
            @RequestParam(required = false) Integer state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        
        // 验证管理员权限
        Object adminLogin = session.getAttribute("ADMIN_LOGIN");
        if (adminLogin == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "需要管理员权限"));
        }

        int offset = Math.max(page, 0) * Math.max(size, 1);
        
        // 查询所有批号（可按企业ID筛选）
        List<Map<String, Object>> items = unifiedBatchMapper.selectAllBatches(
            batchType, 
            enterpriseId, 
            state, 
            offset, 
            size
        );
        
        int total = unifiedBatchMapper.countAllBatches(
            batchType, 
            enterpriseId, 
            state
        );

        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", items);
        
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    /**
     * 获取当前企业的所有批号（不分页）
     */
    @GetMapping("/my-batches")
    @Operation(summary = "获取我的所有批号")
    public ResponseEntity<ApiResponse<?>> myBatches(HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录"));
        }

        List<Map<String, Object>> items = unifiedBatchMapper.selectByEnterpriseId(node.getNodeId());
        
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    /**
     * 按批号类型查询
     */
    @GetMapping("/by-type/{batchType}")
    @Operation(summary = "按类型查询批号")
    public ResponseEntity<ApiResponse<?>> byType(
            @PathVariable String batchType,
            HttpSession session) {
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录"));
        }

        // 查询指定类型的批号（当前企业）
        List<Map<String, Object>> items = unifiedBatchMapper.selectAllBatches(
            batchType, 
            node.getNodeId(), 
            null, 
            0, 
            1000
        );
        
        return ResponseEntity.ok(ApiResponse.success(items));
    }
}

