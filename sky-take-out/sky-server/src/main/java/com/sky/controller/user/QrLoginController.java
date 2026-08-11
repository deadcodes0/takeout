package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.QrLoginService;
import com.sky.vo.QrCheckVO;
import com.sky.vo.QrLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 二维码扫码登录控制器
 */
@RestController
@RequestMapping("/user/qr-login")
@Slf4j
@Api(tags = "C端二维码扫码登录相关接口")
public class QrLoginController {

    @Autowired
    private QrLoginService qrLoginService;

    /**
     * 生成二维码登录链接
     * @return 包含二维码链接和会话标识
     */
    @GetMapping("/generate")
    @ApiOperation("生成二维码登录链接")
    public Result<QrLoginVO> generateQrCode() {
        log.info("生成二维码登录链接");
        QrLoginVO vo = qrLoginService.generateQrCode();
        return Result.success(vo);
    }

    /**
     * 微信授权回调接口
     * @param code 微信返回的授权码
     * @param state 会话标识
     * @return 提示页面
     */
    @GetMapping(value = "/callback", produces = "text/html;charset=UTF-8")
    @ApiOperation("微信授权回调")
    public String callback(@RequestParam("code") String code,
                           @RequestParam("state") String state) {
        try {
            // 1. 调用你的 service 处理登录（即你贴出来的那套逻辑）
            qrLoginService.handleCallback(code, state);

            // 2. 【重点】返回一个美观的提示页面给手机端看
           return "<html>" +
                   "<head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'><title>登录成功</title></head>" +
                   "<body style='display:flex;justify-content:center;align-items:center;height:100vh;font-family:sans-serif;background:#f0f0f0;'>" +
                   "<div style='background:white;padding:40px;border-radius:16px;text-align:center;box-shadow:0 4px 12px rgba(0,0,0,0.1);'>" +
                   "<div style='font-size:60px;'>✅</div>" +
                   "<h2 style='margin:20px 0 10px;color:#07c160;'>登录成功</h2>" +
                   "<p style='color:#666;'>请返回电脑端继续操作</p>" +
                   "<p style='color:#999;font-size:12px;margin-top:30px;'>此页面可手动关闭</p>" +
                   "</div></body></html>";

        } catch (Exception e) {
            // 如果失败，也返回一个错误页面给手机看
            return "<html><body><h2>登录失败，请重新扫码</h2><p>" + e.getMessage() + "</p></body></html>";
        }
    }
    /**
     * 检查登录状态（前端轮询）
     * @param sessionId 会话标识
     * @return 登录状态信息
     */
    @GetMapping("/check")
    @ApiOperation("检查登录状态")
    public Result<QrCheckVO> checkLogin(@RequestParam("sessionId") String sessionId) {
        log.info("检查登录状态，sessionId={}", sessionId);
        QrCheckVO vo = qrLoginService.checkLoginStatus(sessionId);
        return Result.success(vo);
    }

}