package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.Province;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProvinceMapper {
    Province selectById(@Param("provId") Integer provId);
    List<Province> selectAll();
    int insert(Province entity);
    int updateById(Province entity);
    int deleteById(@Param("provId") Integer provId);
}

