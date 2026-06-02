package com.huice.test.mapper;

import com.huice.test.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user WHERE id=#{id}")
    User findById(Long id);
    @Select("SELECT * FROM user LIMIT #{start}, #{limit}")
    List<User> findAll(@Param("start") int start,@Param("limit") int size);

    @Insert("INSERT INTO user (username, email, password) VALUES (#{username}, #{email}, #{password})")
    @Options(useGeneratedKeys = true,keyProperty = "id")
    void insert(User u);

    @Delete("DELETE FROM user WHERE id = #{id}")
    void deleteById(Long id);
}
