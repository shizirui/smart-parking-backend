package com.shizirui.service.impl;


import com.shizirui.exception.BusinessException;
import com.shizirui.mapper.*;
import com.shizirui.pojo.entity.*;
import com.shizirui.service.FileStorageService;
import com.shizirui.service.ParkingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParkingServiceImpl implements ParkingService {

    private final ParkingRecordMapper parkingRecordMapper;
    private final VehicleMapper vehicleMapper;
    private final MonthlyCardMapper monthlyCardMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final CameraDeviceMapper cameraDeviceMapper;
    private final PlateRecognitionLogMapper recognitionLogMapper;
    private final FileStorageService fileStorageService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${parking.hourly-rate:10.0}")
    private Double hourlyRate;

    @Value("${parking.free-minutes:15}")
    private Integer freeMinutes;

    @Value("${parking.daily-max-fee:80.0}")
    private Double dailyMaxFee;

    /**
     * 处理车牌识别结果的核心方法
     */

    @Transactional
    public Map<String, Object> handlePlateDetection(
            String plateNumber,
            Double confidence,
            LocalDateTime detectTime,
            String cameraId,
            MultipartFile image) {

        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 保存识别日志
            savePlateRecognitionLog(plateNumber, confidence, cameraId, detectTime, true, null);

            // 2. 保存图片
            String imageUrl = fileStorageService.saveImage(image, "plates/" + plateNumber);
            log.info("图片保存成功: {}", imageUrl);

            // 3. 查询摄像头信息,判断是入口还是出口
            CameraDevice camera = cameraDeviceMapper.findByCameraId(cameraId);
            if (camera == null) {
                throw new BusinessException("摄像头不存在: " + cameraId);
            }

            boolean isEntry = camera.getType() == 1; // 1入口, 2出口

            // 4. 检查是否有未结束的停车记录
            ParkingRecord activeRecord = parkingRecordMapper.findByPlateNumberAndStatus(plateNumber, 0); // 0停车中

            if (isEntry) {
                // ===== 入场逻辑 =====
                if (activeRecord != null) {
                    // 已经有停车记录,可能是重复识别
                    log.warn("车辆已在场内: {}", plateNumber);
                    result.put("action", "duplicate_entry");
                    result.put("recordId", activeRecord.getId());
                    result.put("message", "车辆已在场内");
                    result.put("allowPass", false);
                    return result;
                }

                // 处理入场
                result = handleVehicleEntry(plateNumber, camera, imageUrl, detectTime);

            } else {
                // ===== 出场逻辑 =====
                if (activeRecord == null) {
                    // 没有停车记录
                    log.warn("未找到停车记录: {}", plateNumber);
                    result.put("action", "no_record");
                    result.put("message", "未找到入场记录");
                    result.put("allowPass", false);
                    return result;
                }

                // 处理出场
                result = handleVehicleExit(activeRecord, camera, imageUrl, detectTime);
            }

            // 5. 更新摄像头识别次数
            camera.setRecognitionCount(camera.getRecognitionCount() + 1);
            camera.setLastHeartbeatTime(LocalDateTime.now());
            cameraDeviceMapper.updateById(camera);

            return result;

        } catch (Exception e) {
            log.error("车牌识别处理异常: {}", e.getMessage(), e);
            // 保存错误日志
            savePlateRecognitionLog(plateNumber, confidence, cameraId, detectTime, false, e.getMessage());
            throw new BusinessException("处理失败: " + e.getMessage());
        }
    }

    /**
     * 处理车辆入场
     */
    private Map<String, Object> handleVehicleEntry(
            String plateNumber,
            CameraDevice camera,
            String imageUrl,
            LocalDateTime entryTime) {

        Map<String, Object> result = new HashMap<>();

        // 1. 查找或创建车辆记录
        Vehicle vehicle = vehicleMapper.findByPlateNumber(plateNumber);
        if (vehicle == null) {
            vehicle = createTemporaryVehicle(plateNumber);
        }

        // 2. 检查是否有月卡
        boolean hasMonthlyCard = checkMonthlyCard(vehicle.getId(), camera.getParkingLotId());

        // 3. 分配车位
        ParkingSpace space = allocateParkingSpace(camera.getParkingLotId());
        if (space == null) {
            result.put("action", "entry_failed");
            result.put("message", "车位已满");
            result.put("allowPass", false);
            return result;
        }

        // 4. 创建停车记录
        ParkingRecord record = new ParkingRecord();
        record.setVehicleId(vehicle.getId());
        record.setUserId(vehicle.getUserId());
        record.setParkingLotId(camera.getParkingLotId());
        record.setParkingSpaceId(space.getId());
        record.setPlateNumber(plateNumber);
        record.setEntryTime(entryTime);
        record.setEntryCameraId(camera.getCameraId());
        record.setEntryImageUrl(imageUrl);
        record.setIsMonthlyCard(hasMonthlyCard ? 1 : 0);
        record.setStatus(0); // 停车中
        record.setFee(BigDecimal.ZERO);
        record.setDiscountAmount(BigDecimal.ZERO);
        record.setActualFee(BigDecimal.ZERO);
        record.setPaymentStatus(0);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        parkingRecordMapper.insert(record);

        // 5. 更新车位状态
        space.setStatus(1); // 占用
        space.setCurrentVehicleId(vehicle.getId());
        space.setLastUpdateTime(LocalDateTime.now());
        parkingSpaceMapper.updateById(space);

        // 6. 缓存停车记录(用于快速查询)
        String cacheKey = "parking:active:" + plateNumber;
        redisTemplate.opsForValue().set(cacheKey, record.getId(), 24, TimeUnit.HOURS);

        // 7. 构建返回结果
        result.put("action", "entry");
        result.put("recordId", record.getId());
        result.put("vehicleId", vehicle.getId());
        result.put("userId", vehicle.getUserId());
        result.put("entryTime", entryTime);
        result.put("parkingSpace", space.getSpaceNumber());
        result.put("isMonthlyCard", hasMonthlyCard);
        result.put("allowPass", true);
        result.put("message", hasMonthlyCard ? "月卡用户,欢迎光临!" : "入场成功,欢迎光临!");

        log.info("车辆入场成功: 车牌={}, 车位={}, 月卡={}", plateNumber, space.getSpaceNumber(), hasMonthlyCard);

        return result;
    }

    /**
     * 处理车辆出场
     */
    private Map<String, Object> handleVehicleExit(
            ParkingRecord record,
            CameraDevice camera,
            String imageUrl,
            LocalDateTime exitTime) {

        Map<String, Object> result = new HashMap<>();

        // 1. 更新停车记录
        record.setExitTime(exitTime);
        record.setExitCameraId(camera.getCameraId());
        record.setExitImageUrl(imageUrl);
        record.setStatus(1); // 已离场
        record.setUpdatedAt(LocalDateTime.now());

        // 2. 计算停车时长(分钟)
        Duration duration = Duration.between(record.getEntryTime(), exitTime);
        int minutes = (int) duration.toMinutes();
        record.setDurationMinutes(minutes);

        // 3. 计算费用
        BigDecimal fee;
        boolean allowExit;

        if (record.getIsMonthlyCard() == 1) {
            // 月卡用户免费
            fee = BigDecimal.ZERO;
            allowExit = true;
            result.put("message", "月卡用户,感谢光临!");
        } else {
            // 普通用户计算费用
            fee = calculateFee(minutes);
            record.setFee(fee);
            record.setActualFee(fee);

            // 检查是否已支付
            boolean isPaid = record.getPaymentStatus() == 1;

            if (isPaid) {
                // 已支付,检查是否在有效期内
                LocalDateTime payTime = getPaymentTime(record.getPaymentId());
                allowExit = checkPaymentValid(payTime, exitTime);
                result.put("message", allowExit ? "支付验证通过,请通行!" : "支付已超时,请重新支付!");
            } else {
                // 未支付
                if (minutes <= freeMinutes) {
                    // 在免费时间内
                    allowExit = true;
                    result.put("message", "免费时间内,请通行!");
                } else {
                    // 需要支付
                    allowExit = false;
                    result.put("message", "请先支付停车费!");
                }
            }
        }

        // 4. 保存记录
        parkingRecordMapper.updateById(record);

        // 5. 释放车位
        if (record.getParkingSpaceId() != null) {
            ParkingSpace space = parkingSpaceMapper.selectById(record.getParkingSpaceId());
            if (space != null) {
                space.setStatus(0); // 空闲
                space.setCurrentVehicleId(null);
                space.setLastUpdateTime(LocalDateTime.now());
                parkingSpaceMapper.updateById(space);
            }
        }

        // 6. 清除缓存
        String cacheKey = "parking:active:" + record.getPlateNumber();
        redisTemplate.delete(cacheKey);

        // 7. 构建返回结果
        result.put("action", "exit");
        result.put("recordId", record.getId());
        result.put("plateNumber", record.getPlateNumber());
        result.put("entryTime", record.getEntryTime());
        result.put("exitTime", exitTime);
        result.put("duration", formatDuration(minutes));
        result.put("fee", fee);
        result.put("isPaid", record.getPaymentStatus() == 1);
        result.put("isMonthlyCard", record.getIsMonthlyCard() == 1);
        result.put("allowPass", allowExit);

        log.info("车辆出场处理完成: 车牌={}, 时长={}分钟, 费用={}, 放行={}",
                record.getPlateNumber(), minutes, fee, allowExit);

        return result;
    }

    /**
     * 计算停车费用
     */
    private BigDecimal calculateFee(int minutes) {
        if (minutes <= freeMinutes) {
            return BigDecimal.ZERO;
        }

        // 减去免费时间
        int chargeableMinutes = minutes - freeMinutes;

        // 按小时计费,不足1小时按1小时计算
        int hours = (int) Math.ceil(chargeableMinutes / 60.0);

        BigDecimal fee = BigDecimal.valueOf(hourlyRate)
                .multiply(BigDecimal.valueOf(hours))
                .setScale(2, RoundingMode.HALF_UP);

        // 不超过单日最高费用
        BigDecimal maxFee = BigDecimal.valueOf(dailyMaxFee);
        return fee.compareTo(maxFee) > 0 ? maxFee : fee;
    }

    /**
     * 检查月卡是否有效
     */
    private boolean checkMonthlyCard(Long vehicleId, Long parkingLotId) {
        MonthlyCard card = monthlyCardMapper.findActiveCardByVehicleAndParkingLot(
                vehicleId, parkingLotId, LocalDateTime.now());
        return card != null;
    }

    /**
     * 分配车位
     */
    private ParkingSpace allocateParkingSpace(Long parkingLotId) {
        return parkingSpaceMapper.findFirstByParkingLotIdAndStatus(parkingLotId, 0); // 0空闲
    }

    /**
     * 创建临时车辆记录
     */
    private Vehicle createTemporaryVehicle(String plateNumber) {
        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber(plateNumber);
        vehicle.setStatus(1);
        vehicle.setCreatedAt(LocalDateTime.now());
        vehicle.setUpdatedAt(LocalDateTime.now());
        vehicleMapper.insert(vehicle);
        return vehicle;
    }

    /**
     * 保存识别日志
     */
    private void savePlateRecognitionLog(
            String plateNumber,
            Double confidence,
            String cameraId,
            LocalDateTime recognitionTime,
            boolean success,
            String errorMessage) {

        PlateRecognitionLog log = new PlateRecognitionLog();
        log.setCameraId(cameraId);
        log.setPlateNumber(plateNumber);
        log.setConfidence(BigDecimal.valueOf(confidence));
        log.setRecognitionTime(recognitionTime);
        log.setSuccess(success ? 1 : 0);
        log.setErrorMessage(errorMessage);
        log.setCreatedAt(LocalDateTime.now());

        recognitionLogMapper.insert(log);
    }

    /**
     * 格式化时长
     */
    private String formatDuration(int minutes) {
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (hours > 0) {
            return hours + "小时" + mins + "分钟";
        }
        return mins + "分钟";
    }

    /**
     * 获取支付时间
     */
    private LocalDateTime getPaymentTime(Long paymentId) {
        // 从数据库或缓存获取支付时间
        // 这里简化处理
        return LocalDateTime.now();
    }

    /**
     * 检查支付是否有效(15分钟内)
     */
    private boolean checkPaymentValid(LocalDateTime payTime, LocalDateTime exitTime) {
        if (payTime == null) {
            return false;
        }
        Duration duration = Duration.between(payTime, exitTime);
        return duration.toMinutes() <= 15;
    }


    public void updateCameraHeartbeat(String cameraId, Integer status) {
        CameraDevice camera = cameraDeviceMapper.findByCameraId(cameraId);
        if (camera != null) {
            camera.setStatus(status);
            camera.setLastHeartbeatTime(LocalDateTime.now());
            cameraDeviceMapper.updateById(camera);
        }
    }
}