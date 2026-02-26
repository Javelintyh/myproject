package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiCode;
import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.entity.*;
import com.gdou.suyuan1.mapper.*;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/trace")
@Tag(name = "消费者朔源", description = "根据溯源码返回完整朔源链路")
public class TraceController {

    private final RetaBatchMapper retaBatchMapper;
    private final WholBatchMapper wholBatchMapper;
    private final SlauBatchMapper slauBatchMapper;
    private final FarmBatchMapper farmBatchMapper;
    private final NodeInfoMapper nodeInfoMapper;

    public TraceController(RetaBatchMapper retaBatchMapper, WholBatchMapper wholBatchMapper, SlauBatchMapper slauBatchMapper, FarmBatchMapper farmBatchMapper, NodeInfoMapper nodeInfoMapper) {
        this.retaBatchMapper = retaBatchMapper;
        this.wholBatchMapper = wholBatchMapper;
        this.slauBatchMapper = slauBatchMapper;
        this.farmBatchMapper = farmBatchMapper;
        this.nodeInfoMapper = nodeInfoMapper;
    }

    @GetMapping
    @Operation(summary = "溯源查询")
    public ResponseEntity<ApiResponse<?>> trace(@RequestParam("sid") String sourceId) {
        RetaBatch rb = retaBatchMapper.selectBySourceId(sourceId);
        if (rb == null) { return ResponseEntity.status(404).body(ApiResponse.error(ApiCode.NOT_FOUND.code(), "无此溯源码")); }
        WholBatch wb = rb.getWbId() == null ? null : wholBatchMapper.selectById(rb.getWbId());
        SlauBatch sb = (wb == null || wb.getSbId() == null) ? null : slauBatchMapper.selectById(wb.getSbId());
        FarmBatch fb = (sb == null || sb.getFbId() == null) ? null : farmBatchMapper.selectById(sb.getFbId());

        Map<String, Object> data = new HashMap<>();
        data.put("retaBatch", rb);
        data.put("wholBatch", wb);
        data.put("slauBatch", sb);
        data.put("farmBatch", fb);
        if (rb.getRetaId() != null) data.put("reta", nodeInfoMapper.selectById(rb.getRetaId()));
        if (wb != null && wb.getWholId() != null) data.put("whol", nodeInfoMapper.selectById(wb.getWholId()));
        if (sb != null && sb.getSlauId() != null) data.put("slau", nodeInfoMapper.selectById(sb.getSlauId()));
        if (fb != null && fb.getFarmId() != null) data.put("farm", nodeInfoMapper.selectById(fb.getFarmId()));
        return ResponseEntity.ok(ApiResponse.success(data));
    }
}



