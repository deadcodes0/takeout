package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrdersSubmitDTO implements Serializable {

    //地址簿id
    @NotNull(message = "地址簿id不能为空")
    private Long addressBookId;
    //付款方式
    @NotNull(message = "支付方式不能为空")
    @Min(value = 1, message = "付款方式：1-微信，2-支付宝")
    @Max(value = 2, message = "付款方式：1-微信，2-支付宝")
    private Integer payMethod;
    //备注
    private String remark;
    //预计送达时间
    @NotNull(message = "预计送达时间不能为空")
    @FutureOrPresent(message = "预计送达时间不能是过去的时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimatedDeliveryTime;
    //配送状态  1立即送出  0选择具体时间
    @NotNull(message = "配送状态不能为空")
    @Min(value = 0, message = "配送状态最小是0")
    @Max(value = 1, message = "配送状态最大是1")
    private Integer deliveryStatus;
    //餐具数量
    @NotNull(message = "餐具数量不能为空")
    @Min(value = 0, message = "餐具数量最小是0")
    @Max(value = 10, message = "餐具数量最大是10")
    private Integer tablewareNumber;
    //餐具数量状态  1按餐量提供  0选择具体数量
    @NotNull(message = "餐具数量状态不能为空")
    @Min(value = 0, message = "餐具数量状态：0-选择具体数量，1-按餐量提供")
    @Max(value = 1, message = "餐具数量状态：0-选择具体数量，1-按餐量提供")
    private Integer tablewareStatus;
    //打包费
    private Integer packAmount;
    //总金额
    @NotNull(message = "总金额不能为空")
    @DecimalMin(value = "0.01", message = "总金额必须大于0")
    private BigDecimal amount;

    //下单使用的用户优惠券id（逗号分隔，可选）
    private String couponIds;
}
