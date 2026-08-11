package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 二维码登录状态检查返回VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrCheckVO implements Serializable {

    private static final long serialVersionUID = 1L;

    // 登录状态：WAITING-等待扫码, SUCCESS-登录成功, EXPIRED-二维码过期
    private String status;

    // 登录成功后的用户ID
    private Long userId;

    // 登录成功后的JWT令牌
    private String token;

    // 微信openid
    private String openid;

    // 是否为新用户（通过扫码首次登录，需要完善信息）
    private Boolean isNewUser;

}