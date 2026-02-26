package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.FarmBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FarmBatchMapper {
    FarmBatch selectById(@Param("fbId") Integer fbId);
    List<FarmBatch> selectByBatchId(@Param("batchId") String batchId);
    List<FarmBatch> selectAll();
    List<FarmBatch> selectByFarmId(@Param("farmId") Integer farmId);
    int insert(FarmBatch entity);
    int updateById(FarmBatch entity);
    int deleteById(@Param("fbId") Integer fbId);
    String getMaxBatchIdByPrefix(@Param("prefix") String prefix);
}
