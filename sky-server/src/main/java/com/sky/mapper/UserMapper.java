package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * ClassName: UserMapper
 * Description:
 *
 * @Author lyt
 * @Create 2025/11/25 11:10
 * @Version 1.0
 */
@Mapper
public interface UserMapper {

    @Select("select * from user where openid = #{openid}")
    User getByOpenId(@Param("openid") String openid);


    void insert(User user);
}
