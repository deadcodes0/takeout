package com.sky.mapper;

import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

@Mapper
public interface UserMapper {
    /**
     * 根据openid获取User
     * @param openid
     */
    @Select("SELECT * FROM sky_take_out.user WHERE openid = #{openid}")
    User getuserByOpenId(String openid);

    /**
     * 插入user
     * @param user
     */
    void insert(User user);

    /**
     * 根据id获取user
     * @param userId
     * @return
     */
    @Select("SELECT * FROM user WHERE id = #{userId}")
    User getById(Long userId);

    /**
     * 根据电话号码查询用户
     * @param phone
     * @return
     */
    @Select("SELECT * FROM user WHERE phone = #{phone}")
    User getByPhone(String phone);

    /**
     * 修改个人信息
     * @param userUpdate
     * @return
     */
    int update(User userUpdate);

    /**
     * 根据时间范围统计新增用户数量
     * @param begin 开始时间
     * @param end 结束时间
     * @return 新增用户数量
     */
    Integer countByTime(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);
}
