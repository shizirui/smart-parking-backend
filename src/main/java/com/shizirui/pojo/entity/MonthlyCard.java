package com.shizirui.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("monthly_card")
public class MonthlyCard {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("card_no")
    private String cardNo;

    @TableField("user_id")
    private Long userId;

    @TableField("vehicle_id")
    private Long vehicleId;

    @TableField("parking_lot_id")
    private Long parkingLotId;

    @TableField("card_type")
    private Integer cardType;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("original_price")
    private java.math.BigDecimal originalPrice;

    @TableField("actual_price")
    private java.math.BigDecimal actualPrice;

    @TableField("payment_id")
    private Long paymentId;

    @TableField("status")
    private Integer status;

    @TableField("suspend_start_time")
    private LocalDateTime suspendStartTime;

    @TableField("suspend_end_time")
    private LocalDateTime suspendEndTime;

    @TableField("usage_count")
    private Integer usageCount;

    @TableField("last_use_time")
    private LocalDateTime lastUseTime;

    @TableField("auto_renew")
    private Integer autoRenew;

    @TableField("remark")
    private String remark;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}