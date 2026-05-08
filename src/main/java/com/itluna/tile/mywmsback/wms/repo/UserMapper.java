package com.itluna.tile.mywmsback.wms.repo;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itluna.tile.mywmsback.wms.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("select * from users where username = #{username} limit 1")
    User findByUsername(String username);
}
