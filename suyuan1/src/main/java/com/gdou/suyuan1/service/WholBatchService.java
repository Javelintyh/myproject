package com.gdou.suyuan1.service;

import com.gdou.suyuan1.entity.WholBatch;
import com.gdou.suyuan1.mapper.WholBatchMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class WholBatchService {
    private final WholBatchMapper wholBatchMapper;

    public WholBatchService(WholBatchMapper wholBatchMapper) {
        this.wholBatchMapper = wholBatchMapper;
    }

    public boolean existsByBatchId(String batchId) {
        List<WholBatch> list = wholBatchMapper.selectByBatchId(batchId);
        return list != null && !list.isEmpty();
    }

    public int create(WholBatch entity) { return wholBatchMapper.insert(entity); }

    public int update(WholBatch entity) { return wholBatchMapper.updateById(entity); }

    public int delete(Integer wbId) { return wholBatchMapper.deleteById(wbId); }

    /**
     * 生成下一个批号
     * 格式：WB + 日期(YYYYMMDD) + 3位序号
     */
    public String generateNextBatchId() {
        // 获取今天的日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String today = dateFormat.format(new Date());
        String prefix = "WB" + today;
        
        // 查询今天已有的最大序号
        String maxBatchId = wholBatchMapper.getMaxBatchIdByPrefix(prefix);
        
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
        System.out.println("生成新批发批号: " + newBatchId);
        return newBatchId;
    }
}

