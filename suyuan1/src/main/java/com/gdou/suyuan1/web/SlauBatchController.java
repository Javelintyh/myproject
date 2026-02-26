package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.dto.SlauBatchDtos;
import com.gdou.suyuan1.entity.SlauBatch;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.mapper.SlauBatchMapper;
import com.gdou.suyuan1.mapper.UnifiedBatchMapper;
import com.gdou.suyuan1.service.SlauBatchService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/slau/batch")
@Tag(name = "屠宰批号", description = "屠宰企业批号增删改查与进场确认")
public class SlauBatchController {

    private final SlauBatchService slauBatchService;
    private final SlauBatchMapper slauBatchMapper;
    private final UnifiedBatchMapper unifiedBatchMapper;

    public SlauBatchController(SlauBatchService slauBatchService, SlauBatchMapper slauBatchMapper, UnifiedBatchMapper unifiedBatchMapper) {
        this.slauBatchService = slauBatchService;
        this.slauBatchMapper = slauBatchMapper;
        this.unifiedBatchMapper = unifiedBatchMapper;
    }

    @GetMapping("/exists")
    @Operation(summary = "批号唯一性校验", description = "检查屠宰批号是否存在")
    public ResponseEntity<ApiResponse<?>> exists(@RequestParam String batchId) {
        boolean exists = slauBatchService.existsByBatchId(batchId);
        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/next-id")
    @Operation(summary = "获取下一个屠宰批号")
    public ResponseEntity<ApiResponse<?>> nextId() {
        String next = slauBatchService.generateNextBatchId();
        Map<String, Object> data = new HashMap<>();
        data.put("nextBatchId", next);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @PostMapping("/create")
    @Operation(summary = "新建屠宰批号")
    public ResponseEntity<ApiResponse<?>> create(@RequestBody @jakarta.validation.Valid SlauBatchDtos.CreateRequest req, HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        System.out.println("=== 创建屠宰批号 ===");
        System.out.println("slauId: " + node.getNodeId() + ", fbId: " + req.getFbId() + ", type: " + req.getType());
        
        SlauBatch e = new SlauBatch();
        // 自动生成批号：根据上一个批号顺序递增
        String autoBatchId = slauBatchService.generateNextBatchId();
        e.setBatchId(autoBatchId);
        e.setSlauId(node.getNodeId());
        e.setFbId(req.getFbId());
        e.setType(req.getType());
        e.setQuaId(req.getQuaId());
        e.setTestName(req.getTestName());
        e.setBatchDate(req.getBatchDate());
        e.setState(1);
        
        System.out.println("自动生成的批号: " + autoBatchId);
        
        int result = slauBatchService.create(e);
        System.out.println("创建结果 - affected rows: " + result + ", 生成的sbId: " + e.getsbId());
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询屠宰批号")
    public ResponseEntity<ApiResponse<?>> list(@RequestParam(required = false) Integer state,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(defaultValue = "sb_id") String sortBy,
                                  @RequestParam(defaultValue = "desc") String order,
                                  HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        // 使用统一视图查询
        int offset = Math.max(page, 0) * Math.max(size, 1);
        List<Map<String, Object>> list = unifiedBatchMapper.selectAllBatches("slau", node.getNodeId(), state, offset, size);
        int total = unifiedBatchMapper.countAllBatches("slau", node.getNodeId(), state);
        
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", list);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    @GetMapping("/detail/{sbId}")
    @Operation(summary = "查询屠宰批号详情")
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Integer sbId) {
        SlauBatch batch = slauBatchMapper.selectById(sbId);
        if (batch == null) {
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批号不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(batch));
    }

    // 进场确认流转：1待确认 -> 2已确认
    @PostMapping("/submit/{sbId}")
    @Operation(summary = "提交审核")
    public ResponseEntity<ApiResponse<?>> submit(@PathVariable Integer sbId) {
        slauBatchMapper.updateState(sbId, 2);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/confirm/{sbId}")
    @Operation(summary = "上游确认")
    public ResponseEntity<ApiResponse<?>> confirm(@PathVariable Integer sbId) {
        slauBatchMapper.updateState(sbId, 2);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/update")
    @Operation(summary = "更新屠宰批号")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody @jakarta.validation.Valid SlauBatchDtos.UpdateRequest req, HttpSession session) {
        System.out.println("🔄 [SlauBatchController] 开始处理更新请求");
        System.out.println("📋 [SlauBatchController] 请求数据: " + req.toString());
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { 
            System.out.println("❌ [SlauBatchController] 用户未登录");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); 
        }
        
        System.out.println("👤 [SlauBatchController] 当前用户: " + node.getNodeId() + " (" + node.getName() + "), 类型: " + node.getType());
        
        // 先查询现有记录
        SlauBatch existing = slauBatchMapper.selectById(req.getSbId());
        if (existing == null) {
            System.out.println("❌ [SlauBatchController] 批号不存在，ID: " + req.getSbId());
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批号不存在"));
        }
        
        System.out.println("📋 [SlauBatchController] 现有记录状态: " + existing.getState());
        
        // 验证权限：只能更新自己的批号
        if (!node.getNodeId().equals(existing.getSlauId())) {
            System.out.println("❌ [SlauBatchController] 权限验证失败，用户ID: " + node.getNodeId() + ", 批号所属ID: " + existing.getSlauId());
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权限操作此批号"));
        }
        
        System.out.println("✅ [SlauBatchController] 权限验证通过");
        
        // 状态更新权限控制：屠宰企业不能自己确认通过
        if (req.getState() != null && req.getState() == 2) {
            // 检查是否是屠宰企业试图确认通过
            if (node.getType() == 2) {
                System.out.println("❌ [SlauBatchController] 屠宰企业不能自己确认通过，必须等待上游企业确认");
                return ResponseEntity.status(403).body(ApiResponse.error(403, "屠宰企业不能自己确认通过，必须等待上游企业确认"));
            }
            System.out.println("✅ [SlauBatchController] 状态更新权限验证通过，允许确认通过");
        }
        
        // 只更新传入的字段，保留原有数据
        if (req.getType() != null) existing.setType(req.getType());
        if (req.getQuaId() != null) existing.setQuaId(req.getQuaId());
        if (req.getTestName() != null) existing.setTestName(req.getTestName());
        if (req.getBatchDate() != null) existing.setBatchDate(req.getBatchDate());
        if (req.getState() != null) existing.setState(req.getState());
        
        System.out.println("🔄 [SlauBatchController] 更新状态: " + existing.getState() + " → " + req.getState());
        
        slauBatchService.update(existing);
        System.out.println("✅ [SlauBatchController] 更新完成");
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/delete/{sbId}")
    @Operation(summary = "删除屠宰批号")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer sbId) {
        slauBatchService.delete(sbId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/offline/{sbId}")
    @Operation(summary = "下架屠宰批号")
    public ResponseEntity<ApiResponse<?>> offline(@PathVariable Integer sbId) {
        SlauBatch e = new SlauBatch();
        e.setsbId(sbId);
        e.setState(0);
        slauBatchMapper.updateById(e);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}

