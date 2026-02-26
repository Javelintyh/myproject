package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.SlauBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SlauBatchMapper {
    SlauBatch selectById(@Param("sbId") Integer sbId);
    List<SlauBatch> selectByBatchId(@Param("batchId") String batchId);
    List<SlauBatch> selectAll();
    List<SlauBatch> selectBySlauAndState(@Param("slauId") Integer slauId, @Param("state") Integer state);
    List<SlauBatch> selectBySlauAndStatePaged(@Param("slauId") Integer slauId, @Param("state") Integer state,
                                              @Param("offset") int offset, @Param("limit") int limit,
                                              @Param("sortBy") String sortBy, @Param("order") String order);
    int countBySlauAndState(@Param("slauId") Integer slauId, @Param("state") Integer state);
    List<SlauBatch> selectBySlauId(@Param("slauId") Integer slauId);
    List<Map<String, Object>> selectForUpstreamConfirmByFarm(@Param("farmId") Integer farmId, @Param("state") Integer state,
                                                   @Param("name") String name,
                                                   @Param("offset") int offset, @Param("limit") int limit);
    int countForUpstreamConfirmByFarm(@Param("farmId") Integer farmId, @Param("state") Integer state,
                                      @Param("name") String name);
    int insert(SlauBatch entity);
    int updateById(SlauBatch entity);
    int deleteById(@Param("sbId") Integer sbId);
    int updateState(@Param("sbId") Integer sbId, @Param("state") Integer state);
    String getMaxBatchIdByPrefix(@Param("prefix") String prefix);
}

