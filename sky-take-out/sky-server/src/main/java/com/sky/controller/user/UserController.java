package com.sky.controller.user;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.entity.User;
import com.sky.properties.JwtProperties;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.utils.JwtUtil;
import com.sky.vo.UserLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/user")
@Slf4j
@Api("C端用户相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtProperties jwtProperties;
//    /**
//     * C端用户登录
//     * @param weChatUserLoginDTO
//     * @return
//     */
//    @PostMapping("/login")
//    public Result<WeChatUserLoginVO> login(@RequestBody WeChatUserLoginDTO weChatUserLoginDTO) {
//        log.info("微信用户登录{}", weChatUserLoginDTO.getCode());
//
//        User user = userService.wxLogin(weChatUserLoginDTO);
//
//        Map<String, Object> claims = new HashMap<>();
//        claims.put(JwtClaimsConstant.USER_ID, user.getId());
//
//        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);
//        WeChatUserLoginVO userLoginVO = WeChatUserLoginVO.builder().id(user.getId()).token(token).openid(user.getOpenid()).build();
//        return Result.success(userLoginVO);
//    }

    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
       log.info("用户登录{}", userLoginDTO.getPhone());

        User user = userService.userLogin(userLoginDTO);

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());

        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);
        UserLoginVO userLoginVO = UserLoginVO.builder()
                .name(user.getName())
                .phone(user.getPhone())
                .sex(user.getSex())
                .avatar(user.getAvatar())
                .id(user.getId())
                .token(token)
                .build();
        return Result.success(userLoginVO);
    }

    /**
     * 用户注册
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public Result<UserLoginVO> register(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户注册：{}", userLoginDTO.getPhone());

        User user = userService.register(userLoginDTO);

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());

        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .name(user.getName())
                .phone(user.getPhone())
                .sex(user.getSex())
                .avatar(user.getAvatar())
                .token(token)
                .build();
        return Result.success(userLoginVO);
    }

    @PutMapping
    @ApiOperation("修改个人信息")
    public Result<UserLoginVO> update(@RequestBody User userUpdate) {
        log.info("修改个人信息");
        User user = userService.update(userUpdate);
        UserLoginVO res = UserLoginVO.builder()
                .id(user.getId())
                .name(user.getName())
                .phone(user.getPhone())
                .sex(user.getSex())
                .avatar(user.getAvatar())
                .build();
        return Result.success(res);
    }

    /**
     * 根据id获取用户信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("获取用户信息")
    public Result<UserLoginVO> getUserInfo(@PathVariable Long id) {
        log.info("获取用户信息，id={}", id);
        User user = userService.getUserById(id);
        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .name(user.getName())
                .phone(user.getPhone())
                .sex(user.getSex())
                .avatar(user.getAvatar())
                .build();
        return Result.success(userLoginVO);
    }


}
