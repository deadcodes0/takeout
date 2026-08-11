package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.dto.WeChatUserLoginDTO;
import com.sky.entity.User;
import com.sky.vo.UserLoginVO;

public interface UserService {

    /**
     * 微信登录
     * @param weChatUserLoginDTO
     * @return
     */
    User wxLogin(WeChatUserLoginDTO weChatUserLoginDTO);

    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    User userLogin(UserLoginDTO userLoginDTO);

    /**
     * 用户注册
     * @param userLoginDTO
     * @return
     */
    User register(UserLoginDTO userLoginDTO);

    /**
     * 修改个人信息
     * @param userUpdate
     * @return
     */
    User update(User userUpdate);

    /**
     * 根据id获取用户信息
     * @param id
     * @return
     */
    User getUserById(Long id);


}
