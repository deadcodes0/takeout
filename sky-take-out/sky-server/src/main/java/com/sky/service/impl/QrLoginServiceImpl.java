package com.sky.service.impl;

import com.sky.constant.JwtClaimsConstant;
import com.sky.entity.User;
import com.sky.entity.WechatTokenResponse;
import com.sky.mapper.UserMapper;
import com.sky.properties.JwtProperties;
import com.sky.properties.WeChatProperties;
import com.sky.service.QrLoginService;
import com.sky.utils.JwtUtil;
import com.sky.utils.WechatMpUtil;
import com.sky.vo.QrCheckVO;
import com.sky.vo.QrLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 二维码扫码登录服务实现类
 */
@Service
@Slf4j
public class QrLoginServiceImpl implements QrLoginService {

    // Redis中存储key的前缀，便于区分业务
    private static final String LOGIN_PREFIX = "wx_qr_login:";
    // 二维码有效时间（秒），建议120~300秒
    private static final long TIMEOUT_SECONDS = 120;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private WechatMpUtil wechatMpUtil;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtProperties jwtProperties;

    //status字段 作为redis的key
    private static final String STATUS_KEY = "status";

    //status状态字段
    private static final String WAITING = "WAITING";
    private static final String SUCCESS = "SUCCESS";
    private static final String EXPIRED = "EXPIRED";


    /**
     * 生成二维码登录链接
     */
    @Override
    public QrLoginVO generateQrCode() {
        log.info("生成二维码登录链接");

        // 生成一个随机的state，作为本次登录会话的唯一标识
        String sessionId = UUID.randomUUID().toString().replace("-", "");

        // 拼接完整的Redis key，例如 "wx_qr_login:abc123"
        String key = LOGIN_PREFIX + sessionId;

        // 存储初始状态字符串 "WAITING"，并设置过期时间
        Map<String, Object> data = new HashMap<>();
        data.put(STATUS_KEY, WAITING);
        redisTemplate.opsForValue().set(key, data, TIMEOUT_SECONDS, TimeUnit.SECONDS);

        // 对redirect_uri进行URL编码（必须）
        String encodedRedirect = URLEncoder.encode(weChatProperties.getMpRedirectUri(), StandardCharsets.UTF_8);

        // 构造微信OAuth2授权链接，使用snsapi_base静默授权（只获取openid，不弹窗）
        // 注意：末尾必须带 #wechat_redirect
        String authUrl = String.format(
                "https://open.weixin.qq.com/connect/oauth2/authorize?appid=%s&redirect_uri=%s&response_type=code&scope=snsapi_base&state=%s#wechat_redirect",
                weChatProperties.getMpAppid(),
                encodedRedirect,
                sessionId
        );

        log.info("生成的授权链接: {}", authUrl);

        // 返回VO：前端用qrUrl生成二维码，用sessionId轮询登录状态
        return QrLoginVO.builder()
                .qrUrl(authUrl)
                .sessionId(sessionId)
                .build();
    }

    /**
     * 处理微信授权回调
     */
    @Override
    public void handleCallback(String code, String state) {
        log.info("处理微信授权回调，code={}, state={}", code, state);

        // 0. 校验state是否存在于Redis中，防止无效回调
        String key = LOGIN_PREFIX + state;
        Object existingData = redisTemplate.opsForValue().get(key);
        if (existingData == null) {
            log.error("无效的state，state={}，可能二维码已过期或不存在", state);
            throw new RuntimeException("二维码已过期或无效，请重新获取");
        }

        // 1. 用code换取网页授权access_token和openid
        WechatTokenResponse tokenResp = wechatMpUtil.getAccessToken(code);

        // 如果响应中包含errcode，说明换取失败（如code无效或过期）
        if (tokenResp.getErrcode() != null) {
            log.error("微信授权失败，errcode={}, errmsg={}", tokenResp.getErrcode(), tokenResp.getErrmsg());
            throw new RuntimeException("微信授权失败：" + tokenResp.getErrmsg());
        }

        // 从响应中提取openid
        String openid = tokenResp.getOpenid();
        log.info("获取到openid: {}", openid);

        // 2. 查询或创建用户
        User user = userMapper.getuserByOpenId(openid);
        boolean isNewUser = false;
        if (user == null) {
            // 用户不存在，创建新用户
            user = User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
            isNewUser = true;
            log.info("创建新用户，openid={}", openid);
        } else {
            // 判断是否为新用户：手机号为空则视为新用户，需要完善信息
            isNewUser = (user.getPhone() == null || user.getPhone().isEmpty());
            log.info("用户已存在，userId={}，isNewUser={}", user.getId(), isNewUser);
        }

        // 3. 生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);

        // 4. 更新Redis状态为成功，并附带用户信息（key已在前面定义）
        Map<String, Object> data = new HashMap<>();
        data.put(JwtClaimsConstant.STATUS, SUCCESS);
        data.put(JwtClaimsConstant.USER_ID, user.getId());
        data.put(JwtClaimsConstant.TOKEN, token);
        data.put(JwtClaimsConstant.OPEN_ID, openid);
        data.put("isNewUser", isNewUser);
        redisTemplate.opsForValue().set(key, data, TIMEOUT_SECONDS, TimeUnit.SECONDS);

        log.info("登录成功，更新Redis状态");
    }

    /**
     * 检查登录状态
     */
    @Override
    public QrCheckVO checkLoginStatus(String sessionId) {
        log.info("检查登录状态，sessionId={}", sessionId);

        String key = LOGIN_PREFIX + sessionId;

        // 从Redis中获取值
        Object obj = redisTemplate.opsForValue().get(key);

        // 如果obj为null，说明缓存已过期或从未存在，视为二维码已过期
        if (obj == null) {
            log.info("二维码已过期");
            return QrCheckVO.builder()
                    .status(EXPIRED)
                    .build();
        }

        // 如果obj是Map类型，则强转
        Map<String, Object> data = (Map<String, Object>) obj;
        String status = (String) data.get(STATUS_KEY);

        // 如果状态是"SUCCESS"，表示用户已扫码并授权，返回用户信息
        if (SUCCESS.equals(status)) {
            Long userId = (Long) data.get(JwtClaimsConstant.USER_ID);
            String token = (String) data.get(JwtClaimsConstant.TOKEN);
            String openid = (String) data.get(JwtClaimsConstant.OPEN_ID);
            Boolean isNewUser = (Boolean) data.get("isNewUser");

            log.info("登录成功，userId={}，isNewUser={}", userId, isNewUser);

            return QrCheckVO.builder()
                    .status(SUCCESS)
                    .userId(userId)
                    .token(token)
                    .openid(openid)
                    .isNewUser(isNewUser)
                    .build();
        }

        // 否则返回当前状态（"WAITING"或其他）
        return QrCheckVO.builder()
                .status(status)
                .build();
    }

}