package com.gdou.suyuan1.mapper;

import com.gdou.suyuan1.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminMapper {
    Admin selectById(@Param("adminId") Integer adminId);
    List<Admin> selectAll();
    List<Admin> selectPaged(@Param("offset") int offset, @Param("limit") int limit);
    int countAll();
    int insert(Admin entity);
    int updateById(Admin entity);
    int deleteById(@Param("adminId") Integer adminId);
}

