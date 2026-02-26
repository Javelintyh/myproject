package com.gdou.suyuan1.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface UnifiedBatchMapper {
    
    /**
     * 查询所有批号（从视图）
     */
    List<Map<String, Object>> selectAllBatches(@Param("batchType") String batchType,
                                                @Param("enterpriseId") Integer enterpriseId,
                                                @Param("state") Integer state,
                                                @Param("offset") int offset,
                                                @Param("limit") int limit);
    
    /**
     * 统计批号数量
     */
    int countAllBatches(@Param("batchType") String batchType,
                        @Param("enterpriseId") Integer enterpriseId,
                        @Param("state") Integer state);
    
    /**
     * 按企业ID查询批号
     */
    List<Map<String, Object>> selectByEnterpriseId(@Param("enterpriseId") Integer enterpriseId);
    
    /**
     * 按批号类型查询
     */
    List<Map<String, Object>> selectByBatchType(@Param("batchType") String batchType);
}

