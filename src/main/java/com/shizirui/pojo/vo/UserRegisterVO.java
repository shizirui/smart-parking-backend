package com.shizirui.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisterVO {


    // 用户ID
    private Long uerId;

    // 用户名
    private String username;

}
