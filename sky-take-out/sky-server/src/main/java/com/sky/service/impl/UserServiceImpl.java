package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.dto.WeChatUserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.BusinessException;
import com.sky.exception.LoginFailedException;
import com.sky.exception.RegisterFailedException;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import com.sky.utils.PasswordEncoderUtil;
import com.sky.vo.UserLoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    public static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";

    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private UserMapper userMapper;

    /**
     * 微信登录
     * @param weChatUserLoginDTO
     * @return
     */
    @Override
    public User wxLogin(WeChatUserLoginDTO weChatUserLoginDTO) {
        String openid = getOpenId(weChatUserLoginDTO.getCode());
        if (openid == null) {
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }

        User user = userMapper.getuserByOpenId(openid);
        if (user == null) {
            user = User.builder().openid(openid).createTime(LocalDateTime.now()).build();
            userMapper.insert(user);
        }
        return user;
    }

    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    public User userLogin(UserLoginDTO userLoginDTO) {
        // 1. 根据手机号查询用户
        User user = userMapper.getByPhone(userLoginDTO.getPhone());

        // 2. 用户不存在，返回错误
        if (user == null) {
            throw new LoginFailedException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 3. 验证密码
        if (!PasswordEncoderUtil.matches(userLoginDTO.getPassword(), user.getPassword())) {
            throw new LoginFailedException(MessageConstant.PASSWORD_ERROR);
        }

        // 4. 登录成功，返回用户信息
        return user;
    }

    /**
     * 用户注册
     */
    public User register(UserLoginDTO userLoginDTO) {
        // 1. 检查手机号是否已注册
        User existUser = userMapper.getByPhone(userLoginDTO.getPhone());
        if (existUser != null) {
            throw new RegisterFailedException("该手机号已注册");
        }

        // 2. 创建新用户（加密密码）
        User user = User.builder()
                .name(userLoginDTO.getName())
                .phone(userLoginDTO.getPhone())
                .password(PasswordEncoderUtil.encode(userLoginDTO.getPassword()))
                .createTime(LocalDateTime.now())
                .build();

        // 3. 保存到数据库
        userMapper.insert(user);

        return user;
    }

    /**
     * 修改个人信息
     * @param userUpdate
     * @return
     */
    public User update(User userUpdate) {
        if (BaseContext.getCurrentId() == null) {
            throw new UserNotLoginException("用户未登录");
        }
        
        // 如果密码不为空，则加密密码
        if (userUpdate.getPassword() != null && !userUpdate.getPassword().isEmpty()) {
            userUpdate.setPassword(PasswordEncoderUtil.encode(userUpdate.getPassword()));
        }
        
        int cnt = userMapper.update(userUpdate);
        if (cnt == 0) {
            throw new BusinessException("用户信息更新失败");
        }
        User res = userMapper.getById(userUpdate.getId());
        return res;
    }

    /**
     * 根据id获取用户信息
     * @param id
     * @return
     */
    @Override
    public User getUserById(Long id) {
        return userMapper.getById(id);
    }



    /**
     * 调用微信接口服务，获取微信用户的openid
     * @param code
     * @return
     */
    private String getOpenId(String code) {
        Map<String, String> params = new HashMap<>();
        params.put("appid", weChatProperties.getAppid());
        params.put("secret", weChatProperties.getSecret());
        params.put("js_code", code);
        params.put("grant_type", "authorization_code");
        String json = HttpClientUtil.doGet(WX_LOGIN, params);

        JSONObject jsonObject = JSON.parseObject(json);
        String openid = jsonObject.getString("openid");
        return openid;
    }
}
