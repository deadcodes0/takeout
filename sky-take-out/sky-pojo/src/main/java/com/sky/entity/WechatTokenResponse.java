package com.sky.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 微信网页授权access_token接口响应实体
 */
@Data
public class WechatTokenResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    // 错误码，请求成功时不存在
    private Integer errcode;

    // 错误信息
    private String errmsg;

    // 网页授权接口调用凭证
    @JsonProperty("access_token")
    private String accessToken;

    // access_token接口调用凭证超时时间，单位（秒）
    @JsonProperty("expires_in")
    private Integer expiresIn;

    // 用户刷新access_token
    @JsonProperty("refresh_token")
    private String refreshToken;

    // 用户唯一标识
    private String openid;

    // 用户授权的作用域
    private String scope;

    // 是否为快照页模式虚拟用户，0-否，1-是
    @JsonProperty("is_snapshotuser")
    private Integer isSnapshotuser;

    // 用户统一标识（仅在绑定开放平台时返回）
    private String unionid;

}