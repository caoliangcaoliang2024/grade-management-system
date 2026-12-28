package com.jxust.grade.mapper;

import com.jxust.grade.entity.SysUser;
import org.apache.ibatis.annotations.Param;

/**
 * 系统用户 Mapper
 */
public interface UserMapper {

    SysUser findByUsername(String username);

    SysUser findById(Long id);

    int insert(SysUser user);

    int update(SysUser user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(Long id);
}