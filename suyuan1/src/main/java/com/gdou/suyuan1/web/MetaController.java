package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiResponse;
import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.mapper.CityMapper;
import com.gdou.suyuan1.mapper.ProvinceMapper;
import com.gdou.suyuan1.mapper.NodeInfoMapper;
import com.gdou.suyuan1.mapper.FarmBatchMapper;
import com.gdou.suyuan1.mapper.SlauBatchMapper;
import com.gdou.suyuan1.mapper.WholBatchMapper;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/meta")
@Tag(name = "元数据", description = "省/市/节点企业/上游批号下拉")
public class MetaController {

    private final ProvinceMapper provinceMapper;
    private final CityMapper cityMapper;
    private final NodeInfoMapper nodeInfoMapper;
    private final FarmBatchMapper farmBatchMapper;
    private final SlauBatchMapper slauBatchMapper;
    private final WholBatchMapper wholBatchMapper;

    public MetaController(ProvinceMapper provinceMapper, CityMapper cityMapper, NodeInfoMapper nodeInfoMapper, FarmBatchMapper farmBatchMapper, SlauBatchMapper slauBatchMapper, WholBatchMapper wholBatchMapper) {
        this.provinceMapper = provinceMapper;
        this.cityMapper = cityMapper;
        this.nodeInfoMapper = nodeInfoMapper;
        this.farmBatchMapper = farmBatchMapper;
        this.slauBatchMapper = slauBatchMapper;
        this.wholBatchMapper = wholBatchMapper;
    }

    @GetMapping("/provinces")
    @Operation(summary = "省列表")
    public ResponseEntity<ApiResponse<?>> provinces() { return ResponseEntity.ok(ApiResponse.success(provinceMapper.selectAll())); }

    @GetMapping("/cities")
    @Operation(summary = "市列表")
    public ResponseEntity<ApiResponse<?>> cities(@RequestParam Integer provId) { return ResponseEntity.ok(ApiResponse.success(cityMapper.selectByProv(provId))); }

    // type: 1养殖 2屠宰 3批发 4零售
    @GetMapping("/nodes")
    @Operation(summary = "企业列表（按区域与类型）")
    public ResponseEntity<ApiResponse<?>> nodes(@RequestParam(required = false) Integer provId,
                                   @RequestParam(required = false) Integer cityId,
                                   @RequestParam Integer type) {
        List<NodeInfo> list = nodeInfoMapper.selectByRegionAndType(provId, cityId, type);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // 上游批号：养殖给屠宰
    @GetMapping("/farm-batches")
    @Operation(summary = "养殖上游批号")
    public ResponseEntity<ApiResponse<?>> farmBatches(@RequestParam Integer farmId) {
        return ResponseEntity.ok(ApiResponse.success(farmBatchMapper.selectByFarmId(farmId)));
    }

    // 上游批号：屠宰给批发
    @GetMapping("/slau-batches")
    @Operation(summary = "屠宰上游批号")
    public ResponseEntity<ApiResponse<?>> slauBatches(@RequestParam Integer slauId) {
        return ResponseEntity.ok(ApiResponse.success(slauBatchMapper.selectBySlauId(slauId)));
    }

    // 上游批号：批发给零售
    @GetMapping("/whol-batches")
    @Operation(summary = "批发上游批号")
    public ResponseEntity<ApiResponse<?>> wholBatches(@RequestParam Integer wholId) {
        return ResponseEntity.ok(ApiResponse.success(wholBatchMapper.selectByWholId(wholId)));
    }
}

