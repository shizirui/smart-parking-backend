package com.shizirui.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginVO {


    //用户Id
    private Long userId;

    //用户名
    private String username;

    //令牌
    private String token;

    //过期时间
    private long expiresIn;

}
