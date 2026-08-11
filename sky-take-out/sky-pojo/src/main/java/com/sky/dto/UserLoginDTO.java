package com.sky.dto;


import lombok.Data;

@Data
public class UserLoginDTO {
    //用户名
    private String name;

    private String phone;

    private String password;
}
