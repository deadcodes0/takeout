package com.sky.dto;


import lombok.Data;

@Data
public class UserUpdateDTO {
    private Long id;
    //用户名
    private String name;

    private String phone;
    //0男 或 1女
    private Integer sex;

    private String idNumber;

    private String password;
}
