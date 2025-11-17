package com.shizirui.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;


import java.time.LocalDateTime;

@Data
@TableName("parking_space")
public class ParkingSpace {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("parking_lot_id")
    private Long parkingLotId;

    @TableField("space_number")
    private String spaceNumber;

    @TableField("floor")
    private Integer floor;

    @TableField("zone")
    private String zone;

    @TableField("type")
    private Integer type;

    @TableField("status")
    private Integer status;

    @TableField("current_vehicle_id")
    private Long currentVehicleId;

    @TableField("last_update_time")
    private LocalDateTime lastUpdateTime;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
