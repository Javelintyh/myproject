package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.WholBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface WholBatchMapper {
    WholBatch selectById(@Param("wbId") Integer wbId);
    List<WholBatch> selectByBatchId(@Param("batchId") String batchId);
    List<WholBatch> selectAll();
    List<WholBatch> selectByWholId(@Param("wholId") Integer wholId);
    List<WholBatch> selectByWholAndState(@Param("wholId") Integer wholId, @Param("state") Integer state);
    List<WholBatch> selectByWholAndStatePaged(@Param("wholId") Integer wholId, @Param("state") Integer state,
                                              @Param("offset") int offset, @Param("limit") int limit,
                                              @Param("sortBy") String sortBy, @Param("order") String order);
    int countByWholAndState(@Param("wholId") Integer wholId, @Param("state") Integer state);
    List<Map<String, Object>> selectForUpstreamConfirmBySlau(@Param("slauId") Integer slauId, @Param("state") Integer state,
                                                   @Param("name") String name,
                                                   @Param("offset") int offset, @Param("limit") int limit);
    int countForUpstreamConfirmBySlau(@Param("slauId") Integer slauId, @Param("state") Integer state,
                                      @Param("name") String name);
    int insert(WholBatch entity);
    int updateById(WholBatch entity);
    int deleteById(@Param("wbId") Integer wbId);
    int updateState(@Param("wbId") Integer wbId, @Param("state") Integer state);
    String getMaxBatchIdByPrefix(@Param("prefix") String prefix);
}

