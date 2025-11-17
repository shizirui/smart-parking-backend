package com.shizirui.pojo.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("plate_recognition_log")
public class PlateRecognitionLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("camera_id")
    private String cameraId;

    @TableField("parking_lot_id")
    private Long parkingLotId;

    @TableField("plate_number")
    private String plateNumber;

    @TableField("confidence")
    private java.math.BigDecimal confidence;

    @TableField("image_url")
    private String imageUrl;

    @TableField("recognition_time")
    private LocalDateTime recognitionTime;

    @TableField("success")
    private Integer success;

    @TableField("error_message")
    private String errorMessage;

    @TableField("processing_time_ms")
    private Integer processingTimeMs;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
