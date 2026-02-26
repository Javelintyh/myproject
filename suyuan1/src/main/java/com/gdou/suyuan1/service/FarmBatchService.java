package com.gdou.suyuan1.service;

import com.gdou.suyuan1.entity.FarmBatch;
import com.gdou.suyuan1.mapper.FarmBatchMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class FarmBatchService {
    private final FarmBatchMapper farmBatchMapper;

    public FarmBatchService(FarmBatchMapper farmBatchMapper) {
        this.farmBatchMapper = farmBatchMapper;
    }

    public boolean existsByBatchId(String batchId) {
        List<FarmBatch> list = farmBatchMapper.selectByBatchId(batchId);
        return list != null && !list.isEmpty();
    }

    public int create(FarmBatch entity) {
        return farmBatchMapper.insert(entity);
    }

    public int update(FarmBatch entity, boolean publish) {
        System.out.println("🚨🚨🚨 [FarmBatchService] 开始更新养殖批号 - 修复后的版本 🚨🚨🚨");
        System.out.println("📋 [FarmBatchService] 更新前状态: " + entity.getState());
        System.out.println("📋 [FarmBatchService] publish参数: " + publish);
        System.out.println("📋 [FarmBatchService] 完整实体数据: " + entity.toString());
        
        // 移除强制设置状态的逻辑，让前端控制状态更新
        // if (publish) {
        //     entity.setState(2);
        // }
        
        int result = farmBatchMapper.updateById(entity);
        System.out.println("✅ [FarmBatchService] 数据库更新完成，影响行数: " + result);
        System.out.println("🚨🚨🚨 [FarmBatchService] 更新完成 - 状态应该保持为前端指定的值 🚨🚨🚨");
        
        return result;
    }

    public int delete(Integer fbId) {
        return farmBatchMapper.deleteById(fbId);
    }

    /**
     * 生成下一个批号
     * 格式：FB + 日期(YYYYMMDD) + 3位序号
     */
    public String generateNextBatchId() {
        // 获取今天的日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String today = dateFormat.format(new Date());
        String prefix = "FB" + today;
        
        // 查询今天已有的最大序号
        String maxBatchId = farmBatchMapper.getMaxBatchIdByPrefix(prefix);
        
        int nextSequence = 1;
        if (maxBatchId != null && maxBatchId.startsWith(prefix)) {
            try {
                // 提取序号部分（最后3位）
                String sequenceStr = maxBatchId.substring(prefix.length());
                int currentSequence = Integer.parseInt(sequenceStr);
                nextSequence = currentSequence + 1;
            } catch (NumberFormatException e) {
                // 如果解析失败，从1开始
                nextSequence = 1;
            }
        }
        
        // 生成新的批号
        String newBatchId = prefix + String.format("%03d", nextSequence);
        System.out.println("生成新养殖批号: " + newBatchId);
        return newBatchId;
    }
}

