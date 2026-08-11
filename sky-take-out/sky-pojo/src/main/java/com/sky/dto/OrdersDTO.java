package com.sky.dto;

import com.sky.entity.OrderDetail;
import lombok.Data;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrdersDTO implements Serializable {

    private Long id;

    //订单号
    private String number;

    //订单状态 1待付款，2待派送，3已派送，4已完成，5已取消
    @NotNull(message = "订单状态不能为空")
    @Min(value = 1, message = "配送状态最小取值1")
    @Max(value = 5, message = "配送状态最大取值5")
    private Integer status;

    //下单用户id
    private Long userId;

    //地址id
    @NotNull(message = "地址簿id不能为空")
    private Long addressBookId;

    //下单时间
    @PastOrPresent(message = "下单时间不能是未来")
    @NotNull(message = "下单时间不能为空")
    private LocalDateTime orderTime;

    //结账时间
    @PastOrPresent(message = "结账时间不能是未来")
    @NotNull(message = "结账时间不能为空")
    private LocalDateTime checkoutTime;

    //支付方式 1微信，2支付宝
    @NotNull(message = "支付方式不能为空")
    private Integer payMethod;

    //实收金额
    @NotNull(message = "实收金额不能为空")
    private BigDecimal amount;

    //备注
    private String remark;

    //用户名
    @NotBlank(message = "用户名不能为空")
    private String userName;

    //手机号
    @NotBlank(message = "手机号不能为空")
    private String phone;

    //地址
    @NotBlank(message = "地址不能为空")
    private String address;

    //收货人
    @NotBlank(message = "收货人不能为空")
    private String consignee;

    private List<OrderDetail> orderDetails;

}
