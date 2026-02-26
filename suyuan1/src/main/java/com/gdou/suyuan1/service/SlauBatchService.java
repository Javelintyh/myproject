package com.gdou.suyuan1.service;

import com.gdou.suyuan1.entity.SlauBatch;
import com.gdou.suyuan1.mapper.SlauBatchMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class SlauBatchService {
    private final SlauBatchMapper slauBatchMapper;

    public SlauBatchService(SlauBatchMapper slauBatchMapper) {
        this.slauBatchMapper = slauBatchMapper;
    }

    public boolean existsByBatchId(String batchId) {
        List<SlauBatch> list = slauBatchMapper.selectByBatchId(batchId);
        return list != null && !list.isEmpty();
    }

    public int create(SlauBatch entity) {
        return slauBatchMapper.insert(entity);
    }

    public int update(SlauBatch entity) {
        return slauBatchMapper.updateById(entity);
    }

    public int delete(Integer sbId) { return slauBatchMapper.deleteById(sbId); }

    /**
     * 生成下一个批号
     * 格式：SB + 日期(YYYYMMDD) + 3位序号
     */
    public String generateNextBatchId() {
        // 获取今天的日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String today = dateFormat.format(new Date());
        String prefix = "SB" + today;
        
        // 查询今天已有的最大序号
        String maxBatchId = slauBatchMapper.getMaxBatchIdByPrefix(prefix);
        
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
        System.out.println("生成新屠宰批号: " + newBatchId);
        return newBatchId;
    }
}

