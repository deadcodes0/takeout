package com.sky.service;

import com.sky.vo.QrCheckVO;
import com.sky.vo.QrLoginVO;

/**
 * 二维码扫码登录服务接口
 */
public interface QrLoginService {

    /**
     * 生成二维码登录链接
     * @return 包含二维码链接和会话标识的VO
     */
    QrLoginVO generateQrCode();

    /**
     * 处理微信授权回调
     * @param code 微信返回的授权码
     * @param state 会话标识
     */
    void handleCallback(String code, String state);

    /**
     * 检查登录状态
     * @param sessionId 会话标识
     * @return 登录状态信息
     */
    QrCheckVO checkLoginStatus(String sessionId);

}