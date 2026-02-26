package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.City;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CityMapper {
    City selectById(@Param("cityId") Integer cityId);
    List<City> selectAll();
    List<City> selectByProv(@Param("provId") Integer provId);
    int insert(City entity);
    int updateById(City entity);
    int deleteById(@Param("cityId") Integer cityId);
}

