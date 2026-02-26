package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.dto.FarmBatchDtos;
import com.gdou.suyuan1.entity.FarmBatch;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.mapper.FarmBatchMapper;
import com.gdou.suyuan1.service.FarmBatchService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farm/batch")
@Tag(name = "养殖批号", description = "养殖企业批号增删改查")
public class FarmBatchController {

    private final FarmBatchService farmBatchService;
    private final FarmBatchMapper farmBatchMapper;

    public FarmBatchController(FarmBatchService farmBatchService, FarmBatchMapper farmBatchMapper) {
        this.farmBatchService = farmBatchService;
        this.farmBatchMapper = farmBatchMapper;
    }

    @GetMapping("/exists")
    @Operation(summary = "批号唯一性校验")
    public ResponseEntity<ApiResponse<?>> exists(@RequestParam String batchId) {
        boolean exists = farmBatchService.existsByBatchId(batchId);
        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/next-id")
    @Operation(summary = "获取下一个养殖批号")
    public ResponseEntity<ApiResponse<?>> nextId() {
        String next = farmBatchService.generateNextBatchId();
        Map<String, Object> data = new HashMap<>();
        data.put("nextBatchId", next);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @PostMapping("/create")
    @Operation(summary = "新建养殖批号")
    public ResponseEntity<ApiResponse<?>> create(@RequestBody @jakarta.validation.Valid FarmBatchDtos.CreateRequest req, HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        System.out.println("=== 创建养殖批号 ===");
        System.out.println("farmId: " + node.getNodeId() + ", type: " + req.getType());
        
        FarmBatch entity = new FarmBatch();
        // 自动生成批号：根据上一个批号顺序递增
        String autoBatchId = farmBatchService.generateNextBatchId();
        entity.setBatchId(autoBatchId);
        entity.setFarmId(node.getNodeId());
        entity.setType(req.getType());
        entity.setAcqId(req.getAcqId());
        entity.setTestName(req.getTestName());
        entity.setBatchDate(req.getBatchDate());
        entity.setState(1);
        entity.setPublish(true); // 新建批号默认发布
        
        System.out.println("自动生成的批号: " + autoBatchId);
        
        int result = farmBatchService.create(entity);
        System.out.println("创建结果 - affected rows: " + result + ", 生成的fbId: " + entity.getFbId());
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/list")
    @Operation(summary = "按状态查询养殖批号")
    public ResponseEntity<ApiResponse<?>> list(@RequestParam(required = false) Integer state, HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        // 查询该养殖企业的批号
        List<FarmBatch> all = farmBatchMapper.selectAll();
        List<FarmBatch> filtered;
        
        if (state != null) {
            // 按状态过滤
            filtered = all.stream()
                .filter(f -> f.getState() != null && f.getState().equals(state) && node.getNodeId().equals(f.getFarmId()))
                .toList();
        } else {
            // 不过滤状态，返回所有
            filtered = all.stream()
                .filter(f -> node.getNodeId().equals(f.getFarmId()))
                .toList();
        }
        
        // 返回统一格式
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", filtered.size());
        resp.put("items", filtered);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    @GetMapping("/detail/{fbId}")
    @Operation(summary = "查询养殖批号详情")
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Integer fbId) {
        System.out.println("🔄 [FarmBatchController] 开始查询批号详情，ID: " + fbId);
        
        FarmBatch batch = farmBatchMapper.selectById(fbId);
        if (batch == null) {
            System.out.println("❌ [FarmBatchController] 批号不存在，ID: " + fbId);
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批号不存在"));
        }
        
        System.out.println("✅ [FarmBatchController] 查询到批号详情:");
        System.out.println("📋 [FarmBatchController] 批号ID: " + batch.getFbId());
        System.out.println("📋 [FarmBatchController] 批号名称: " + batch.getBatchId());
        System.out.println("📋 [FarmBatchController] 当前状态: " + batch.getState());
        System.out.println("📋 [FarmBatchController] 类型: " + batch.getType());
        System.out.println("📋 [FarmBatchController] 完整记录: " + batch.toString());
        
        return ResponseEntity.ok(ApiResponse.success(batch));
    }

    @PostMapping("/update")
    @Operation(summary = "更新养殖批号")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody @jakarta.validation.Valid FarmBatchDtos.UpdateRequest req, HttpSession session) {
        System.out.println("🔄 [FarmBatchController] 开始处理更新请求");
        System.out.println("📋 [FarmBatchController] 请求数据: " + req.toString());
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { 
            System.out.println("❌ [FarmBatchController] 用户未登录");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); 
        }
        
        System.out.println("👤 [FarmBatchController] 当前用户: " + node.getNodeId() + " (" + node.getName() + ")");
        
        // 先查询现有记录
        FarmBatch existing = farmBatchMapper.selectById(req.getFbId());
        if (existing == null) {
            System.out.println("❌ [FarmBatchController] 批号不存在，ID: " + req.getFbId());
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批号不存在"));
        }
        
        System.out.println("📋 [FarmBatchController] 现有记录状态: " + existing.getState());
        System.out.println("📋 [FarmBatchController] 现有记录详情: " + existing.toString());
        
        // 验证权限：只能更新自己的批号
        if (!node.getNodeId().equals(existing.getFarmId())) {
            System.out.println("❌ [FarmBatchController] 权限验证失败，用户ID: " + node.getNodeId() + ", 批号所属ID: " + existing.getFarmId());
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权限操作此批号"));
        }
        
        System.out.println("✅ [FarmBatchController] 权限验证通过");
        
        // 保存更新前的状态用于对比
        Integer oldState = existing.getState();
        
        // 只更新传入的字段，保留原有数据
        if (req.getType() != null) {
            System.out.println("🔄 [FarmBatchController] 更新类型: " + existing.getType() + " → " + req.getType());
            existing.setType(req.getType());
        }
        if (req.getAcqId() != null) {
            System.out.println("🔄 [FarmBatchController] 更新AcqId: " + existing.getAcqId() + " → " + req.getAcqId());
            existing.setAcqId(req.getAcqId());
        }
        if (req.getTestName() != null) {
            System.out.println("🔄 [FarmBatchController] 更新TestName: " + existing.getTestName() + " → " + req.getTestName());
            existing.setTestName(req.getTestName());
        }
        if (req.getBatchDate() != null) {
            System.out.println("🔄 [FarmBatchController] 更新BatchDate: " + existing.getBatchDate() + " → " + req.getBatchDate());
            existing.setBatchDate(req.getBatchDate());
        }
        if (req.getState() != null) {
            System.out.println("🔄 [FarmBatchController] 更新状态: " + oldState + " → " + req.getState());
            existing.setState(req.getState());
        }
        
        System.out.println("📋 [FarmBatchController] 更新后的记录: " + existing.toString());
        
        try {
            farmBatchService.update(existing, Boolean.TRUE.equals(req.getPublish()));
            System.out.println("✅ [FarmBatchController] 数据库更新成功");
            
            // 验证更新结果
            FarmBatch updated = farmBatchMapper.selectById(req.getFbId());
            System.out.println("🔍 [FarmBatchController] 验证更新结果 - 当前状态: " + updated.getState());
            System.out.println("📋 [FarmBatchController] 验证更新结果 - 完整记录: " + updated.toString());
            
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            System.out.println("💥 [FarmBatchController] 数据库更新失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(ApiResponse.error(500, "更新失败: " + e.getMessage()));
        }
    }

    @PostMapping("/delete/{fbId}")
    @Operation(summary = "删除养殖批号")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer fbId, HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        farmBatchService.delete(fbId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}

