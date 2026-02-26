package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.NodeInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NodeInfoMapper {
    NodeInfo selectById(@Param("nodeId") Integer nodeId);
    NodeInfo selectByCode(@Param("code") String code);
    List<NodeInfo> selectAll();
    List<NodeInfo> selectByRegionAndType(@Param("provId") Integer provId, @Param("cityId") Integer cityId, @Param("type") Integer type);
    List<NodeInfo> selectPagedByQuery(@Param("provId") Integer provId,
                                      @Param("cityId") Integer cityId,
                                      @Param("type") Integer type,
                                      @Param("name") String name,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);
    int countByQuery(@Param("provId") Integer provId,
                     @Param("cityId") Integer cityId,
                     @Param("type") Integer type,
                     @Param("name") String name);
    int insert(NodeInfo entity);
    int updateById(NodeInfo entity);
    int deleteById(@Param("nodeId") Integer nodeId);
}

