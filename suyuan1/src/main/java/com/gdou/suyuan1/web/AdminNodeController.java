package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.mapper.NodeInfoMapper;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/node")
@Tag(name = "节点管理", description = "节点企业注册信息管理")
public class AdminNodeController {

    private final NodeInfoMapper nodeInfoMapper;

    public AdminNodeController(NodeInfoMapper nodeInfoMapper) {
        this.nodeInfoMapper = nodeInfoMapper;
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询节点企业")
    public ResponseEntity<ApiResponse<?>> list(@RequestParam(required = false) Integer provId,
                                               @RequestParam(required = false) Integer cityId,
                                               @RequestParam(required = false) Integer type,
                                               @RequestParam(required = false) String name,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               HttpSession session) {
        // 验证管理员权限
        Object adminLogin = session.getAttribute("ADMIN_LOGIN");
        if (adminLogin == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "需要管理员权限"));
        }
        
        int offset = Math.max(page, 0) * Math.max(size, 1);
        List<NodeInfo> items = nodeInfoMapper.selectPagedByQuery(provId, cityId, type, name, offset, size);
        int total = nodeInfoMapper.countByQuery(provId, cityId, type, name);
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", items);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    @PostMapping("/create")
    @Operation(summary = "新建节点企业")
    public ResponseEntity<ApiResponse<?>> create(@RequestBody NodeInfo req, HttpSession session) {
        // 验证管理员权限
        Object adminLogin = session.getAttribute("ADMIN_LOGIN");
        if (adminLogin == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "需要管理员权限"));
        }
        
        nodeInfoMapper.insert(req);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/update")
    @Operation(summary = "更新节点企业")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody NodeInfo req, HttpSession session) {
        // 验证管理员权限
        Object adminLogin = session.getAttribute("ADMIN_LOGIN");
        if (adminLogin == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "需要管理员权限"));
        }
        
        nodeInfoMapper.updateById(req);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/detail/{nodeId}")
    @Operation(summary = "查询企业详情")
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Integer nodeId, HttpSession session) {
        // 验证管理员权限
        Object adminLogin = session.getAttribute("ADMIN_LOGIN");
        if (adminLogin == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "需要管理员权限"));
        }
        
        NodeInfo nodeInfo = nodeInfoMapper.selectById(nodeId);
        if (nodeInfo == null) {
            return ResponseEntity.status(404).body(ApiResponse.error(404, "企业不存在"));
        }
        
        return ResponseEntity.ok(ApiResponse.success(nodeInfo));
    }

    @PostMapping("/delete/{nodeId}")
    @Operation(summary = "删除节点企业")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer nodeId, HttpSession session) {
        // 验证管理员权限
        Object adminLogin = session.getAttribute("ADMIN_LOGIN");
        if (adminLogin == null) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "需要管理员权限"));
        }
        
        nodeInfoMapper.deleteById(nodeId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}


