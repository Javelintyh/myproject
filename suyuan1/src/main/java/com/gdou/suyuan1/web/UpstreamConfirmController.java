package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.entity.SlauBatch;
import com.gdou.suyuan1.entity.WholBatch;
import com.gdou.suyuan1.entity.RetaBatch;
import com.gdou.suyuan1.entity.FarmBatch;
import com.gdou.suyuan1.mapper.SlauBatchMapper;
import com.gdou.suyuan1.mapper.WholBatchMapper;
import com.gdou.suyuan1.mapper.RetaBatchMapper;
import com.gdou.suyuan1.mapper.FarmBatchMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/upstream")
@Tag(name = "上游确认", description = "上游企业对下游批号的进场确认")
public class UpstreamConfirmController {

    private final SlauBatchMapper slauBatchMapper;
    private final WholBatchMapper wholBatchMapper;
    private final RetaBatchMapper retaBatchMapper;
    private final FarmBatchMapper farmBatchMapper;

    public UpstreamConfirmController(SlauBatchMapper slauBatchMapper, WholBatchMapper wholBatchMapper, RetaBatchMapper retaBatchMapper, FarmBatchMapper farmBatchMapper) {
        this.slauBatchMapper = slauBatchMapper;
        this.wholBatchMapper = wholBatchMapper;
        this.retaBatchMapper = retaBatchMapper;
        this.farmBatchMapper = farmBatchMapper;
    }

    // 养殖上游查看屠宰下游待确认列表
    @GetMapping("/slau/list")
    @Operation(summary = "养殖查看屠宰待确认列表")
    public ResponseEntity<ApiResponse<?>> listSlauForFarm(@RequestParam(required = false) String name,
                                                          @RequestParam(required = false) Integer state,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size,
                                                          HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        System.out.println("=== 养殖企业查看屠宰待确认列表 ===");
        System.out.println("farmId: " + node.getNodeId() + ", name: " + name + ", state: " + state + ", page: " + page + ", size: " + size);
        
        int offset = Math.max(page, 0) * Math.max(size, 1);
        List<Map<String, Object>> items = slauBatchMapper.selectForUpstreamConfirmByFarm(node.getNodeId(), state, name, offset, size);
        int total = slauBatchMapper.countForUpstreamConfirmByFarm(node.getNodeId(), state, name);
        
        System.out.println("查询结果 - total: " + total + ", items count: " + items.size());
        if (!items.isEmpty()) {
            System.out.println("第一条数据: " + items.get(0));
        }
        
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", items);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    // 养殖上游确认屠宰批号
    @PostMapping("/slau/confirm/{sbId}")
    @Operation(summary = "养殖确认屠宰批号")
    public ResponseEntity<ApiResponse<?>> confirmSlau(@PathVariable Integer sbId, HttpSession session) {
        System.out.println("🔄 [UpstreamConfirmController] 开始确认屠宰批号，ID: " + sbId);
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { 
            System.out.println("❌ [UpstreamConfirmController] 用户未登录");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); 
        }
        
        // 先查询屠宰批号信息
        SlauBatch slauBatch = slauBatchMapper.selectById(sbId);
        if (slauBatch == null) {
            System.out.println("❌ [UpstreamConfirmController] 屠宰批号不存在，ID: " + sbId);
            return ResponseEntity.status(404).body(ApiResponse.error(404, "屠宰批号不存在"));
        }
        
        // 验证权限：只能确认基于自己养殖批号的屠宰批号
        FarmBatch farmBatch = farmBatchMapper.selectById(slauBatch.getFbId());
        if (farmBatch == null || !farmBatch.getFarmId().equals(node.getNodeId())) {
            System.out.println("❌ [UpstreamConfirmController] 权限验证失败，用户ID: " + node.getNodeId() + ", 养殖批号所属ID: " + (farmBatch != null ? farmBatch.getFarmId() : "null"));
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权限确认此屠宰批号"));
        }
        
        // 验证上游批号状态：养殖批号必须是已确认状态
        if (farmBatch.getState() != 2) {
            System.out.println("❌ [UpstreamConfirmController] 养殖批号未确认，无法确认屠宰批号，养殖批号状态: " + farmBatch.getState());
            return ResponseEntity.status(400).body(ApiResponse.error(400, "上游养殖批号未确认，无法确认屠宰批号"));
        }
        
        System.out.println("✅ [UpstreamConfirmController] 权限和状态验证通过，开始确认屠宰批号");
        slauBatchMapper.updateState(sbId, 2);
        System.out.println("✅ [UpstreamConfirmController] 屠宰批号确认完成");
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 养殖上游取消确认屠宰批号
    @PostMapping("/slau/cancel/{sbId}")
    @Operation(summary = "养殖取消确认屠宰批号")
    public ResponseEntity<ApiResponse<?>> cancelSlau(@PathVariable Integer sbId) {
        slauBatchMapper.updateState(sbId, 1);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 屠宰上游查看批发下游待确认列表
    @GetMapping("/whol/list")
    @Operation(summary = "屠宰查看批发待确认列表")
    public ResponseEntity<ApiResponse<?>> listWholForSlau(@RequestParam(required = false) String name,
                                             @RequestParam(required = false) Integer state,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        System.out.println("=== 屠宰企业查看批发待确认列表 ===");
        System.out.println("slauId: " + node.getNodeId() + ", name: " + name + ", state: " + state);
        
        int offset = Math.max(page, 0) * Math.max(size, 1);
        List<Map<String, Object>> items = wholBatchMapper.selectForUpstreamConfirmBySlau(node.getNodeId(), state, name, offset, size);
        int total = wholBatchMapper.countForUpstreamConfirmBySlau(node.getNodeId(), state, name);
        
        System.out.println("查询结果 - total: " + total + ", items count: " + items.size());
        
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", items);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    // 屠宰上游确认批发批号
    @PostMapping("/whol/confirm/{wbId}")
    @Operation(summary = "屠宰确认批发批号")
    public ResponseEntity<ApiResponse<?>> confirmWhol(@PathVariable Integer wbId, HttpSession session) {
        System.out.println("🔄 [UpstreamConfirmController] 开始确认批发批号，ID: " + wbId);
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { 
            System.out.println("❌ [UpstreamConfirmController] 用户未登录");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); 
        }
        
        // 先查询批发批号信息
        WholBatch wholBatch = wholBatchMapper.selectById(wbId);
        if (wholBatch == null) {
            System.out.println("❌ [UpstreamConfirmController] 批发批号不存在，ID: " + wbId);
            return ResponseEntity.status(404).body(ApiResponse.error(404, "批发批号不存在"));
        }
        
        // 验证权限：只能确认基于自己屠宰批号的批发批号
        SlauBatch slauBatch = slauBatchMapper.selectById(wholBatch.getSbId());
        if (slauBatch == null || !slauBatch.getSlauId().equals(node.getNodeId())) {
            System.out.println("❌ [UpstreamConfirmController] 权限验证失败，用户ID: " + node.getNodeId() + ", 屠宰批号所属ID: " + (slauBatch != null ? slauBatch.getSlauId() : "null"));
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权限确认此批发批号"));
        }
        
        // 验证上游批号状态：屠宰批号必须是已确认状态
        if (slauBatch.getState() != 2) {
            System.out.println("❌ [UpstreamConfirmController] 屠宰批号未确认，无法确认批发批号，屠宰批号状态: " + slauBatch.getState());
            return ResponseEntity.status(400).body(ApiResponse.error(400, "上游屠宰批号未确认，无法确认批发批号"));
        }
        
        System.out.println("✅ [UpstreamConfirmController] 权限和状态验证通过，开始确认批发批号");
        wholBatchMapper.updateState(wbId, 2);
        System.out.println("✅ [UpstreamConfirmController] 批发批号确认完成");
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 屠宰上游取消确认批发批号
    @PostMapping("/whol/cancel/{wbId}")
    @Operation(summary = "屠宰取消确认批发批号")
    public ResponseEntity<ApiResponse<?>> cancelWhol(@PathVariable Integer wbId) {
        wholBatchMapper.updateState(wbId, 1);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 批发上游查看零售下游待确认列表
    @GetMapping("/reta/list")
    @Operation(summary = "批发查看零售待确认列表")
    public ResponseEntity<ApiResponse<?>> listRetaForWhol(@RequestParam(required = false) String name,
                                             @RequestParam(defaultValue = "2") Integer state,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             HttpSession session) {
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); }
        
        System.out.println("DEBUG: 批发商查看零售待确认列表 - wholId: " + node.getNodeId() + ", state: " + state + ", name: " + name);
        
        // 先检查该批发商有哪些批发批号
        List<WholBatch> wholBatches = wholBatchMapper.selectByWholId(node.getNodeId());
        System.out.println("DEBUG: 该批发商的批发批号数量: " + wholBatches.size());
        for (WholBatch wb : wholBatches) {
            System.out.println("DEBUG: 批发批号 " + wb.getWbId() + " - batchId: " + wb.getBatchId() + ", state: " + wb.getState());
        }
        
        // 检查所有零售批号
        List<RetaBatch> allRetaBatches = retaBatchMapper.selectAll();
        System.out.println("DEBUG: 所有零售批号数量: " + allRetaBatches.size());
        for (RetaBatch rb : allRetaBatches) {
            System.out.println("DEBUG: 零售批号 " + rb.getRbId() + " - batchId: " + rb.getBatchId() + ", wbId: " + rb.getWbId() + ", state: " + rb.getState());
        }
        
        int offset = Math.max(page, 0) * Math.max(size, 1);
        List<Map<String, Object>> items = retaBatchMapper.selectForUpstreamConfirmByWhol(node.getNodeId(), state, name, offset, size);
        int total = retaBatchMapper.countForUpstreamConfirmByWhol(node.getNodeId(), state, name);
        
        System.out.println("DEBUG: 查询结果 - total: " + total + ", items count: " + items.size());
        
        Map<String, Object> resp = new HashMap<>();
        resp.put("total", total);
        resp.put("items", items);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    // 批发上游确认零售批号
    @PostMapping("/reta/confirm/{rbId}")
    @Operation(summary = "批发确认零售批号")
    public ResponseEntity<ApiResponse<?>> confirmReta(@PathVariable Integer rbId, HttpSession session) {
        System.out.println("🔄 [UpstreamConfirmController] 开始确认零售批号，ID: " + rbId);
        
        NodeInfo node = (NodeInfo) session.getAttribute("LOGIN_NODE");
        if (node == null) { 
            System.out.println("❌ [UpstreamConfirmController] 用户未登录");
            return ResponseEntity.status(401).body(ApiResponse.error(401, "未登录")); 
        }
        
        // 先查询零售批号信息
        RetaBatch retaBatch = retaBatchMapper.selectById(rbId);
        if (retaBatch == null) {
            System.out.println("❌ [UpstreamConfirmController] 零售批号不存在，ID: " + rbId);
            return ResponseEntity.status(404).body(ApiResponse.error(404, "零售批号不存在"));
        }
        
        // 验证权限：只能确认基于自己批发批号的零售批号
        WholBatch wholBatch = wholBatchMapper.selectById(retaBatch.getWbId());
        if (wholBatch == null || !wholBatch.getWholId().equals(node.getNodeId())) {
            System.out.println("❌ [UpstreamConfirmController] 权限验证失败，用户ID: " + node.getNodeId() + ", 批发批号所属ID: " + (wholBatch != null ? wholBatch.getWholId() : "null"));
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权限确认此零售批号"));
        }
        
        // 验证上游批号状态：批发批号必须是已确认状态
        if (wholBatch.getState() != 2) {
            System.out.println("❌ [UpstreamConfirmController] 批发批号未确认，无法确认零售批号，批发批号状态: " + wholBatch.getState());
            return ResponseEntity.status(400).body(ApiResponse.error(400, "上游批发批号未确认，无法确认零售批号"));
        }
        
        System.out.println("✅ [UpstreamConfirmController] 权限和状态验证通过，开始确认零售批号");
        
        // 更新状态为已确认
        retaBatchMapper.updateState(rbId, 2);
        
        // 生成溯源码
        if (retaBatch.getSourceId() == null || retaBatch.getSourceId().isEmpty()) {
            RetaBatch gen = new RetaBatch();
            gen.setRbId(rbId);
            String sid = com.gdou.suyuan1.util.SourceCodeGenerator.generateSourceId("RB" + rbId);
            gen.setSourceId(sid);
            gen.setSourceQr(com.gdou.suyuan1.util.SourceCodeGenerator.buildQrPayload(sid));
            retaBatchMapper.updateById(gen);
            System.out.println("✅ [UpstreamConfirmController] 批发商确认零售批号，生成溯源码: " + sid);
        }
        
        System.out.println("✅ [UpstreamConfirmController] 零售批号确认完成");
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 批发上游取消确认零售批号
    @PostMapping("/reta/cancel/{rbId}")
    @Operation(summary = "批发取消确认零售批号")
    public ResponseEntity<ApiResponse<?>> cancelReta(@PathVariable Integer rbId) {
        retaBatchMapper.updateState(rbId, 1);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}

