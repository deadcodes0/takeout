package com.sky.dto;

import lombok.Data;

/**
 * 二维码登录请求DTO
 */
@Data
public class QrLoginDTO {
    
    // 设备类型（可选，用于扩展）
    private String deviceType;
    
}