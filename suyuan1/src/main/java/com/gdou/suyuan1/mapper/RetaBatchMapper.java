package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.RetaBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface RetaBatchMapper {
    RetaBatch selectById(@Param("rbId") Integer rbId);
    List<RetaBatch> selectByBatchId(@Param("batchId") String batchId);
    RetaBatch selectBySourceId(@Param("sourceId") String sourceId);
    List<RetaBatch> selectAll();
    List<RetaBatch> selectByRetaAndState(@Param("retaId") Integer retaId, @Param("state") Integer state);
    List<RetaBatch> selectByRetaAndStatePaged(@Param("retaId") Integer retaId, @Param("state") Integer state,
                                              @Param("offset") int offset, @Param("limit") int limit,
                                              @Param("sortBy") String sortBy, @Param("order") String order);
    int countByRetaAndState(@Param("retaId") Integer retaId, @Param("state") Integer state);
    List<Map<String, Object>> selectForUpstreamConfirmByWhol(@Param("wholId") Integer wholId, @Param("state") Integer state,
                                                   @Param("name") String name,
                                                   @Param("offset") int offset, @Param("limit") int limit);
    int countForUpstreamConfirmByWhol(@Param("wholId") Integer wholId, @Param("state") Integer state,
                                      @Param("name") String name);
    int insert(RetaBatch entity);
    int updateById(RetaBatch entity);
    int deleteById(@Param("rbId") Integer rbId);
    int updateState(@Param("rbId") Integer rbId, @Param("state") Integer state);
    String getMaxBatchIdByPrefix(@Param("prefix") String prefix);
}

