package com.shizirui.service;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Map;

public interface ParkingService {

    /**
     * 处理车牌识别结果（入场/出场核心逻辑）
     * @param plateNumber 车牌号
     * @param confidence 识别置信度
     * @param detectTime 识别时间
     * @param cameraId 摄像头ID
     * @param image 车牌图片
     * @return 处理结果
     */
    Map<String, Object> handlePlateDetection(String plateNumber,
                                             Double confidence,
                                             LocalDateTime detectTime,
                                             String cameraId,
                                             MultipartFile image);

    /**
     * 更新摄像头心跳状态
     * @param cameraId 摄像头ID
     * @param status 状态（1正常，0离线等）
     */
    void updateCameraHeartbeat(String cameraId, Integer status);
}
