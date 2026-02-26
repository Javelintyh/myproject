package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiCode;
import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.dto.RetaBatchDtos;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.entity.RetaBatch;
import com.gdou.suyuan1.mapper.RetaBatchMapper;
import com.gdou.suyuan1.mapper.UnifiedBatchMapper;
import com.gdou.suyuan1.service.RetaBatchService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reta/batch")
@Tag(name = "零售批号", description = "零售商批号增删改查")
public class RetaBatchController {
    private final RetaBatchService retaBatchService;
    private final RetaBatchMapper retaBatchMapper;
    private final UnifiedBatchMapper unifiedBatchMapper;

    public RetaBatchController(RetaBatchService retaBatchService, RetaBatchMapper retaBatchMapper, UnifiedBatchMapper unifiedBatchMapper) {
        this.retaBatchService = retaBatchService;
        this.retaBatchMapper = retaBatchMapper;
        this.unifiedBatchMapper = unifiedBatchMapper;
    }

    @GetMapping("/exists")
    @Operation(summary = "批号唯一性校验")
    public ResponseEntity<ApiResponse<?>> exists(@RequestParam String batchId) {
        boolean exists = retaBatchService.existsByBatchId(batchId);
        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/next-id")
    @Operation(summary = "获取下一个零售批号")
    public ResponseEntity<ApiResponse<?>> nextId() {
        String next = retaBatchService.generateNextBatchId();
        Map<String, Object> data = new HashMap<>();
        data.put("nextBatchId", next);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @PostMapping("/create")
    @Operation(summary = "新建零售批号")
    public ResponseEntity<ApiResponse<?>> create(@RequestBody @jakarta.validation.Valid RetaBatchDtos.CreateRequest req, HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        System.out.println("=== 创建零售批号 ===");
        System.out.println("retaId: " + node.getNodeId() + ", wbId: " + req.getWbId() + ", type: " + req.getType());
        
        RetaBatch e = new RetaBatch();
        // 自动生成批号：根据上一个批号顺序递增
        String autoBatchId = retaBatchService.generateNextBatchId();
        e.setBatchId(autoBatchId);
        e.setRetaId(node.getNodeId());
        e.setWbId(req.getWbId());
        e.setType(req.getType());
        e.setBatchDate(req.getBatchDate());
        e.setSourceId(req.getSourceId());
        e.setSourceQr(req.getSourceQr());
        e.setState(1);
        
        System.out.println("自动生成的批号: " + autoBatchId);
        int result = retaBatchService.create(e);
        System.out.println("创建结果 - affected rows: " + result + ", 生成的rbId: " + e.getRbId());
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询零售批号")
    public ResponseEntity<ApiResponse<?>> list(@RequestParam(required = false) Integer state,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(defaultValue = "rb_id") String sortBy,
                                  @RequestParam(defaultValue = "desc") String order,
                                  HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        // 使用统一视图查询
        int offset = Math.max(page, 0) * Math.max(size, 1);
        List<Map<String, Object>> list = unifiedBatchMapper.selectAllBatches("reta", node.getNodeId(), state, offset, size);
        int total = unifiedBatchMapper.countAllBatches("reta", node.getNodeId(), state);
        
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", list);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    // 提交审核：1新建 -> 2待审核
    @PostMapping("/submit/{rbId}")
    @Operation(summary = "提交审核")
    public ResponseEntity<ApiResponse<?>> submit(@PathVariable Integer rbId) {
        System.out.println("DEBUG: 零售商提交审核 - rbId: " + rbId + ", 设置状态为: 2");
        int result = retaBatchMapper.updateState(rbId, 2);
        System.out.println("DEBUG: 更新结果 - affected rows: " + result);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/update")
    @Operation(summary = "更新零售批号")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody @jakarta.validation.Valid RetaBatchDtos.UpdateRequest req, HttpSession session) {
        System.out.println("🔄 [RetaBatchController] 开始处理更新请求");
        System.out.println("📋 [RetaBatchController] 请求数据: " + req.toString());
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { 
            System.out.println("❌ [RetaBatchController] 用户未登录");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); 
        }
        
        System.out.println("👤 [RetaBatchController] 当前用户: " + node.getNodeId() + " (" + node.getName() + "), 类型: " + node.getType());
        
        // 先查询现有记录
        RetaBatch existing = retaBatchMapper.selectById(req.getRbId());
        if (existing == null) {
            System.out.println("❌ [RetaBatchController] 批号不存在，ID: " + req.getRbId());
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批号不存在"));
        }
        
        System.out.println("📋 [RetaBatchController] 现有记录状态: " + existing.getState());
        
        // 验证权限：只能更新自己的批号
        if (!node.getNodeId().equals(existing.getRetaId())) {
            System.out.println("❌ [RetaBatchController] 权限验证失败，用户ID: " + node.getNodeId() + ", 批号所属ID: " + existing.getRetaId());
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权限操作此批号"));
        }
        
        System.out.println("✅ [RetaBatchController] 权限验证通过");
        
        // 状态更新权限控制：零售企业不能自己确认通过
        if (req.getState() != null && req.getState() == 2) {
            // 检查是否是零售企业试图确认通过
            if (node.getType() == 4) {
                System.out.println("❌ [RetaBatchController] 零售企业不能自己确认通过，必须等待上游企业确认");
                return ResponseEntity.status(403).body(ApiResponse.error(403, "零售企业不能自己确认通过，必须等待上游企业确认"));
            }
            System.out.println("✅ [RetaBatchController] 状态更新权限验证通过，允许确认通过");
        }
        
        // 只更新传入的字段，保留原有数据
        if (req.getType() != null) existing.setType(req.getType());
        if (req.getBatchDate() != null) existing.setBatchDate(req.getBatchDate());
        if (req.getSourceId() != null) existing.setSourceId(req.getSourceId());
        if (req.getSourceQr() != null) existing.setSourceQr(req.getSourceQr());
        if (req.getState() != null) existing.setState(req.getState());
        
        System.out.println("🔄 [RetaBatchController] 更新状态: " + existing.getState() + " → " + req.getState());
        
        retaBatchService.update(existing);
        System.out.println("✅ [RetaBatchController] 更新完成");
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/detail/{rbId}")
    @Operation(summary = "查询零售批号详情")
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Integer rbId) {
        RetaBatch rb = retaBatchMapper.selectById(rbId);
        if (rb == null) { 
            return ResponseEntity.status(404).body(ApiResponse.error(ApiCode.NOT_FOUND.code(), "批次不存在")); 
        }
        // 直接返回批号对象，保持与其他批号接口一致
        return ResponseEntity.ok(ApiResponse.success(rb));
    }

    @PostMapping("/delete/{rbId}")
    @Operation(summary = "删除零售批号")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer rbId) {
        retaBatchService.delete(rbId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/offline/{rbId}")
    @Operation(summary = "下架零售批号")
    public ResponseEntity<ApiResponse<?>> offline(@PathVariable Integer rbId) {
        RetaBatch e = new RetaBatch();
        e.setRbId(rbId);
        e.setState(4);
        retaBatchMapper.updateById(e);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}

