package com.shizirui.controller.camera;



import com.shizirui.result.Result;
import com.shizirui.service.ParkingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.Map;



import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping("/api/camera")
@RequiredArgsConstructor
@Tag(name = "摄像头接口", description = "车牌识别相关接口")
public class CameraController {

    private final ParkingService parkingService;

    /**
     * 摄像头上报车牌识别结果
     * Python OCR服务调用此接口
     */
    @Operation(summary = "车牌识别结果上报", description = "Python OCR服务调用此接口上报识别结果")
    @PostMapping("/plate-detected")
    public Result<Map<String, Object>> handlePlateDetection(
            @Parameter(description = "车牌号", required = true, example = "京A12345")
            @RequestParam("plateNumber") String plateNumber,

            @Parameter(description = "识别置信度(0-1)", required = true, example = "0.95")
            @RequestParam("confidence") Double confidence,

            @Parameter(description = "识别时间", required = true, example = "2025-11-11 14:30:00")
            @RequestParam("timestamp") String timestamp,

            @Parameter(description = "摄像头ID", required = true, example = "camera_entry_001")
            @RequestParam("cameraId") String cameraId,

            @Parameter(description = "车牌图片", required = true)
            @RequestParam("image") MultipartFile image) {

        log.info("收到车牌识别结果: 车牌={}, 置信度={}, 摄像头={}", plateNumber, confidence, cameraId);

        try {
            // 1. 验证置信度
            if (confidence < 0.8) {
                log.warn("识别置信度过低: {}", confidence);
                return Result.error("识别置信度过低");
            }

            // 2. 验证车牌号格式
            if (!isValidPlateNumber(plateNumber)) {
                log.warn("车牌号格式错误: {}", plateNumber);
                return Result.error("车牌号格式错误");
            }

            // 3. 解析时间戳
            LocalDateTime detectTime = parseTimestamp(timestamp);

            // 4. 处理车牌检测(核心业务逻辑)
            Map<String, Object> result = parkingService.handlePlateDetection(
                    plateNumber,
                    confidence,
                    detectTime,
                    cameraId,
                    image
            );

            log.info("车牌识别处理完成: 车牌={}, 动作={}, 记录ID={}",
                    plateNumber, result.get("action"), result.get("recordId"));

            return Result.success(result);

        } catch (Exception e) {
            log.error("车牌识别处理失败: 车牌={}, 错误={}", plateNumber, e.getMessage(), e);
            return Result.error("处理失败: " + e.getMessage());
        }
    }

    /**
     * 摄像头心跳接口
     */
    @Operation(summary = "摄像头心跳", description = "摄像头定期上报心跳状态")
    @PostMapping("/heartbeat")
    public Result<Void> heartbeat(
            @Parameter(description = "摄像头ID", required = true)
            @RequestParam("cameraId") String cameraId,

            @Parameter(description = "状态(0离线,1在线,2故障)", example = "1")
            @RequestParam(value = "status", defaultValue = "1") Integer status) {

        try {
            parkingService.updateCameraHeartbeat(cameraId, status);
            return Result.success();
        } catch (Exception e) {
            log.error("摄像头心跳更新失败: cameraId={}, 错误={}", cameraId, e.getMessage());
            return Result.error("心跳更新失败");
        }
    }

    /**
     * 验证车牌号格式
     */
    private boolean isValidPlateNumber(String plateNumber) {
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            return false;
        }
        // 简单验证: 中文+字母+数字, 长度7-8位
        // 如: 京A12345, 京AD12345
        return plateNumber.matches("^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{5,6}$");
    }

    /**
     * 解析时间戳
     */
    private LocalDateTime parseTimestamp(String timestamp) {
        try {
            // 支持ISO格式: 2025-11-10T14:30:00
            if (timestamp.contains("T")) {
                return LocalDateTime.parse(timestamp);
            }
            // 支持自定义格式: 2025-11-10 14:30:00
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(timestamp, formatter);
        } catch (Exception e) {
            log.warn("时间戳解析失败,使用当前时间: {}", timestamp);
            return LocalDateTime.now();
        }
    }
}