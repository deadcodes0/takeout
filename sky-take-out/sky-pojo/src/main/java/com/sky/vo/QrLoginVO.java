package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 二维码登录返回VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrLoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    // 微信授权链接（用于生成二维码）
    private String qrUrl;

    // 会话标识（用于轮询检查登录状态）
    private String sessionId;

}