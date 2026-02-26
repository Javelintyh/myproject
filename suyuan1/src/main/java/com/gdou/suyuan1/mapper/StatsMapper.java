package com.gdou.suyuan1.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface StatsMapper {
    List<Map<String, Object>> countByProv();
    List<Map<String, Object>> countByType();
    List<Map<String, Object>> countMonthly(@Param("months") int months);
}













