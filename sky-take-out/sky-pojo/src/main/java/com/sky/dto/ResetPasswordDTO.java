package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(description = "重置密码时传递的数据模型")
public class ResetPasswordDTO implements Serializable {

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("新密码")
    private String newPassword;

}