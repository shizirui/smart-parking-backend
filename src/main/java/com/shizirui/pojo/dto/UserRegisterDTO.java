package com.shizirui.pojo.dto;

import lombok.Data;

@Data
public class UserRegisterDTO {

    // 用户名
    private String username;

    // 密码
    private String password;

    //电话
    private String phone;

    //车牌号
    private String VehicleNumber;

}
