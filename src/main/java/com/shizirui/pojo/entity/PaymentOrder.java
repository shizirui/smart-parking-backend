package com.shizirui.pojo.entity;



import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("payment_order")
public class PaymentOrder {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("user_id")
    private Long userId;

    @TableField("vehicle_id")
    private Long vehicleId;

    @TableField("parking_record_id")
    private Long parkingRecordId;

    @TableField("order_type")
    private Integer orderType;

    @TableField("amount")
    private java.math.BigDecimal amount;

    @TableField("discount_amount")
    private java.math.BigDecimal discountAmount;

    @TableField("actual_amount")
    private java.math.BigDecimal actualAmount;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("payment_channel")
    private String paymentChannel;

    @TableField("transaction_id")
    private String transactionId;

    @TableField("status")
    private Integer status;

    @TableField("paid_time")
    private LocalDateTime paidTime;

    @TableField("expire_time")
    private LocalDateTime expireTime;

    @TableField("refund_amount")
    private java.math.BigDecimal refundAmount;

    @TableField("refund_time")
    private LocalDateTime refundTime;

    @TableField("qr_code")
    private String qrCode;

    @TableField("notify_url")
    private String notifyUrl;

    @TableField("remark")
    private String remark;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}