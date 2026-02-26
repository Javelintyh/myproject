package com.gdou.suyuan1.service;

import com.gdou.suyuan1.entity.RetaBatch;
import com.gdou.suyuan1.mapper.RetaBatchMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class RetaBatchService {
    private final RetaBatchMapper retaBatchMapper;

    public RetaBatchService(RetaBatchMapper retaBatchMapper) {
        this.retaBatchMapper = retaBatchMapper;
    }

    public boolean existsByBatchId(String batchId) {
        List<RetaBatch> list = retaBatchMapper.selectByBatchId(batchId);
        return list != null && !list.isEmpty();
    }

    public int create(RetaBatch entity) { return retaBatchMapper.insert(entity); }

    public int update(RetaBatch entity) { return retaBatchMapper.updateById(entity); }

    public int delete(Integer rbId) { return retaBatchMapper.deleteById(rbId); }

    /**
     * 生成下一个批号
     * 格式：RB + 日期(YYYYMMDD) + 3位序号
     */
    public String generateNextBatchId() {
        // 获取今天的日期
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String today = dateFormat.format(new Date());
        String prefix = "RB" + today;
        
        // 查询今天已有的最大序号
        String maxBatchId = retaBatchMapper.getMaxBatchIdByPrefix(prefix);
        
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
        System.out.println("生成新零售批号: " + newBatchId);
        return newBatchId;
    }
}

