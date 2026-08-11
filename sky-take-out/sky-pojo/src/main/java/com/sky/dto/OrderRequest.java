package com.sky.dto;


import lombok.Data;

@Data
public class OrderRequest {
    //订单id
    private Long id;

    //取消原因
    private String cancelReason;

    //拒绝原因
    private String rejectionReason;
}
