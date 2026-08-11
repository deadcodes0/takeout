package com.sky.entity;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.groups.Default;
import java.io.Serializable;

import java.math.BigDecimal;

/**
 * 地址簿
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressBook implements Serializable {

    public interface Update extends Default {}
    @NotNull(groups = Update.class, message = "id不能为空")
    private Long id;

    private Long userId;

    @NotBlank(message = "收货人姓名不能为空")
    private String consignee;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^[01]$", message = "性别值必须为0或1")
    private String sex;

    @NotBlank(message = "省级区划编号不能为空")
    private String provinceCode;

    @NotBlank(message = "省级名称不能为空")
    private String provinceName;

    @NotBlank(message = "市级区划编号不能为空")
    private String cityCode;

    @NotBlank(message = "市级名称不能为空")
    private String cityName;

    @NotBlank(message = "区级区划编号不能为空")
    private String districtCode;

    @NotBlank(message = "区级名称不能为空")
    private String districtName;

    @NotBlank(message = "详细地址不能为空")
    private String detail;

    @NotBlank(message = "标签不能为空")
    private String label;
    
    private Integer isDefault;
    
    // 纬度
    private BigDecimal latitude;
    
    // 经度
    private BigDecimal longitude;
}