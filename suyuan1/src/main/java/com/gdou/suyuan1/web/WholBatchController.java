package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiCode;
import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.dto.WholBatchDtos;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.entity.WholBatch;
import com.gdou.suyuan1.mapper.WholBatchMapper;
import com.gdou.suyuan1.mapper.UnifiedBatchMapper;
import com.gdou.suyuan1.service.WholBatchService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/whol/batch")
@Tag(name = "批发批号", description = "批发商批号增删改查与进场确认")
public class WholBatchController {
    private final WholBatchService wholBatchService;
    private final WholBatchMapper wholBatchMapper;
    private final UnifiedBatchMapper unifiedBatchMapper;

    public WholBatchController(WholBatchService wholBatchService, WholBatchMapper wholBatchMapper, UnifiedBatchMapper unifiedBatchMapper) {
        this.wholBatchService = wholBatchService;
        this.wholBatchMapper = wholBatchMapper;
        this.unifiedBatchMapper = unifiedBatchMapper;
    }

    @GetMapping("/exists")
    @Operation(summary = "批号唯一性校验")
    public ResponseEntity<ApiResponse<?>> exists(@RequestParam String batchId) {
        boolean exists = wholBatchService.existsByBatchId(batchId);
        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/next-id")
    @Operation(summary = "获取下一个批发批号")
    public ResponseEntity<ApiResponse<?>> nextId() {
        String next = wholBatchService.generateNextBatchId();
        Map<String, Object> data = new HashMap<>();
        data.put("nextBatchId", next);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @PostMapping("/create")
    @Operation(summary = "新建批发批号")
    public ResponseEntity<ApiResponse<?>> create(@RequestBody @jakarta.validation.Valid WholBatchDtos.CreateRequest req, HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(ApiCode.UNAUTHORIZED.code(), ApiCode.UNAUTHORIZED.defaultMessage())); }
        
        System.out.println("=== 创建批发批号 ===");
        System.out.println("wholId: " + node.getNodeId() + ", sbId: " + req.getSbId() + ", type: " + req.getType());
        
        WholBatch e = new WholBatch();
        // 自动生成批号：根据上一个批号顺序递增
        String autoBatchId = wholBatchService.generateNextBatchId();
        e.setBatchId(autoBatchId);
        e.setWholId(node.getNodeId());
        e.setSbId(req.getSbId());
        e.setType(req.getType());
        e.setBatchDate(req.getBatchDate());
        e.setState(1);
        
        System.out.println("自动生成的批号: " + autoBatchId);
        int result = wholBatchService.create(e);
        System.out.println("创建结果 - affected rows: " + result + ", 生成的wbId: " + e.getWbId());
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询批发批号")
    public ResponseEntity<ApiResponse<?>> list(@RequestParam(required = false) Integer state,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(defaultValue = "wb_id") String sortBy,
                                  @RequestParam(defaultValue = "desc") String order,
                                  HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(ApiCode.UNAUTHORIZED.code(), ApiCode.UNAUTHORIZED.defaultMessage())); }
        
        // 使用统一视图查询
        int offset = Math.max(page, 0) * Math.max(size, 1);
        List<Map<String, Object>> list = unifiedBatchMapper.selectAllBatches("whol", node.getNodeId(), state, offset, size);
        int total = unifiedBatchMapper.countAllBatches("whol", node.getNodeId(), state);
        
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", list);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    @GetMapping("/detail/{wbId}")
    @Operation(summary = "查询批发批号详情")
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Integer wbId) {
        WholBatch batch = wholBatchMapper.selectById(wbId);
        if (batch == null) {
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批号不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(batch));
    }

    // 进场确认流转：2待审核 -> 3已确认
    @PostMapping("/submit/{wbId}")
    @Operation(summary = "提交审核")
    public ResponseEntity<ApiResponse<?>> submit(@PathVariable Integer wbId) {
        System.out.println("DEBUG: 提交审核 - wbId: " + wbId + ", 设置状态为: 2");
        int result = wholBatchMapper.updateState(wbId, 2);
        System.out.println("DEBUG: 更新结果 - affected rows: " + result);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/confirm/{wbId}")
    @Operation(summary = "上游确认")
    public ResponseEntity<ApiResponse<?>> confirm(@PathVariable Integer wbId) {
        wholBatchMapper.updateState(wbId, 2);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/update")
    @Operation(summary = "更新批发批号")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody @jakarta.validation.Valid WholBatchDtos.UpdateRequest req, HttpSession session) {
        System.out.println("🔄 [WholBatchController] 开始处理更新请求");
        System.out.println("📋 [WholBatchController] 请求数据: " + req.toString());
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { 
            System.out.println("❌ [WholBatchController] 用户未登录");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); 
        }
        
        System.out.println("👤 [WholBatchController] 当前用户: " + node.getNodeId() + " (" + node.getName() + "), 类型: " + node.getType());
        
        // 先查询现有记录
        WholBatch existing = wholBatchMapper.selectById(req.getWbId());
        if (existing == null) {
            System.out.println("❌ [WholBatchController] 批号不存在，ID: " + req.getWbId());
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批号不存在"));
        }
        
        System.out.println("📋 [WholBatchController] 现有记录状态: " + existing.getState());
        
        // 验证权限：只能更新自己的批号
        if (!node.getNodeId().equals(existing.getWholId())) {
            System.out.println("❌ [WholBatchController] 权限验证失败，用户ID: " + node.getNodeId() + ", 批号所属ID: " + existing.getWholId());
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权限操作此批号"));
        }
        
        System.out.println("✅ [WholBatchController] 权限验证通过");
        
        // 状态更新权限控制：批发企业不能自己确认通过
        if (req.getState() != null && req.getState() == 2) {
            // 检查是否是批发企业试图确认通过
            if (node.getType() == 3) {
                System.out.println("❌ [WholBatchController] 批发企业不能自己确认通过，必须等待上游企业确认");
                return ResponseEntity.status(403).body(ApiResponse.error(403, "批发企业不能自己确认通过，必须等待上游企业确认"));
            }
            System.out.println("✅ [WholBatchController] 状态更新权限验证通过，允许确认通过");
        }
        
        // 只更新传入的字段，保留原有数据
        if (req.getType() != null) existing.setType(req.getType());
        if (req.getBatchDate() != null) existing.setBatchDate(req.getBatchDate());
        if (req.getState() != null) existing.setState(req.getState());
        
        System.out.println("🔄 [WholBatchController] 更新状态: " + existing.getState() + " → " + req.getState());
        
        wholBatchService.update(existing);
        System.out.println("✅ [WholBatchController] 更新完成");
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/delete/{wbId}")
    @Operation(summary = "删除批发批号")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer wbId) {
        wholBatchService.delete(wbId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/offline/{wbId}")
    @Operation(summary = "下架批发批号")
    public ResponseEntity<ApiResponse<?>> offline(@PathVariable Integer wbId) {
        WholBatch e = new WholBatch();
        e.setWbId(wbId);
        e.setState(4);
        wholBatchMapper.updateById(e);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}

