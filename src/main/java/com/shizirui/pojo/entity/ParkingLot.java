package com.shizirui.pojo.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("parking_lot")
public class ParkingLot {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("location")
    private String location;

    @TableField("latitude")
    private java.math.BigDecimal latitude;

    @TableField("longitude")
    private java.math.BigDecimal longitude;

    @TableField("total_spaces")
    private Integer totalSpaces;

    @TableField("available_spaces")
    private Integer availableSpaces;

    @TableField("hourly_rate")
    private java.math.BigDecimal hourlyRate;

    @TableField("daily_max_fee")
    private java.math.BigDecimal dailyMaxFee;

    @TableField("monthly_card_price")
    private java.math.BigDecimal monthlyCardPrice;

    @TableField("free_minutes")
    private Integer freeMinutes;

    @TableField("floor_count")
    private Integer floorCount;

    @TableField("business_hours")
    private String businessHours;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("status")
    private Integer status;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}