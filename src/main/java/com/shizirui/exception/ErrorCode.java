package com.shizirui.exception;

public enum ErrorCode {

    SUCCESS(200, "操作成功"),

    // 通用错误 400-499
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),

    // 用户相关错误 1000-1099
    USER_NOT_FOUND(1001, "用户不存在"),
    USERNAME_EXISTS(1002, "用户名已存在"),
    PHONE_EXISTS(1003, "手机号已存在"),
    PASSWORD_ERROR(1004, "密码错误"),

    // 车辆相关错误 2000-2099
    VEHICLE_NOT_FOUND(2001, "车辆不存在"),
    PLATE_NUMBER_INVALID(2002, "车牌号格式不正确"),
    PLATE_NUMBER_EXISTS(2003, "车牌号已存在"),

    // 停车相关错误 3000-3099
    PARKING_LOT_FULL(3001, "停车场已满"),
    NO_PARKING_RECORD(3002, "未找到停车记录"),
    VEHICLE_ALREADY_PARKED(3003, "车辆已在场内"),

    // 支付相关错误 4000-4099
    PAYMENT_NOT_FOUND(4001, "支付订单不存在"),
    PAYMENT_EXPIRED(4002, "支付已超时"),
    UNPAID_EXIT(4003, "未支付不允许出场"),

    // 月卡相关错误 5000-5099
    MONTHLY_CARD_EXPIRED(5001, "月卡已过期"),

    // 系统错误 9000-9999
    INTERNAL_ERROR(9000, "系统内部错误");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}