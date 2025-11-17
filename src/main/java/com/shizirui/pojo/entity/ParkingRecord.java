package com.shizirui.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("parking_record")
public class ParkingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("vehicle_id")
    private Long vehicleId;

    @TableField("user_id")
    private Long userId;

    @TableField("parking_lot_id")
    private Long parkingLotId;

    @TableField("parking_space_id")
    private Long parkingSpaceId;

    @TableField("plate_number")
    private String plateNumber;

    @TableField("entry_time")
    private LocalDateTime entryTime;

    @TableField("exit_time")
    private LocalDateTime exitTime;

    @TableField("duration_minutes")
    private Integer durationMinutes;

    @TableField("fee")
    private BigDecimal fee;

    @TableField("discount_amount")
    private BigDecimal discountAmount;

    @TableField("actual_fee")
    private BigDecimal actualFee;

    @TableField("payment_status")
    private Integer paymentStatus; // 0未支付, 1已支付, 2已退款

    @TableField("payment_id")
    private Long paymentId;

    @TableField("is_monthly_card")
    private Integer isMonthlyCard; // 0否, 1是

    @TableField("entry_camera_id")
    private String entryCameraId;

    @TableField("exit_camera_id")
    private String exitCameraId;

    @TableField("entry_image_url")
    private String entryImageUrl;

    @TableField("exit_image_url")
    private String exitImageUrl;

    @TableField("status")
    private Integer status; // 0停车中, 1已离场, 2异常

    @TableField("remark")
    private String remark;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}