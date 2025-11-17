package com.shizirui.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("password")
    private String password;

    @TableField("phone")
    private String phone;

    @TableField("email")
    private String email;

    @TableField("real_name")
    private String realName;

    @TableField("id_card")
    private String idCard;

    //默认为0;0-普通用户，1-管理员
    @TableField("role")
    private Integer role;

    //默认为1;0-禁用；1-正常
    @TableField("status")
    private Integer status;

    @TableField("balance")
    private java.math.BigDecimal balance;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    @TableField("last_login_ip")
    private String lastLoginIp;
}