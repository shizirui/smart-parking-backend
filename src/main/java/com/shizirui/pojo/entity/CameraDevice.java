package com.shizirui.pojo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("camera_device")
public class CameraDevice {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("camera_id")
    private String cameraId;

    @TableField("parking_lot_id")
    private Long parkingLotId;

    @TableField("name")
    private String name;

    @TableField("type")
    private Integer type;

    @TableField("location")
    private String location;

    @TableField("ip_address")
    private String ipAddress;

    @TableField("stream_url")
    private String streamUrl;

    @TableField("status")
    private Integer status;

    @TableField("last_heartbeat_time")
    private LocalDateTime lastHeartbeatTime;

    @TableField("recognition_count")
    private Integer recognitionCount;

    @TableField("error_count")
    private Integer errorCount;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}