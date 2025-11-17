package com.shizirui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shizirui.pojo.entity.ParkingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ParkingRecordMapper extends BaseMapper<ParkingRecord> {

    @Select("SELECT * FROM parking_record WHERE plate_number = #{plateNumber} AND status = #{status} LIMIT 1")
    ParkingRecord findByPlateNumberAndStatus(@Param("plateNumber") String plateNumber, @Param("status") Integer status);

    @Select("SELECT * FROM parking_record WHERE user_id = #{userId} ORDER BY entry_time DESC")
    List<ParkingRecord> findByUserIdOrderByEntryTimeDesc(@Param("userId") Long userId);

    @Select("SELECT * FROM parking_record WHERE user_id = #{userId} AND status = 1 ORDER BY exit_time DESC")
    List<ParkingRecord> findHistoryByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM parking_record WHERE parking_lot_id = #{parkingLotId} AND status = 0")
    int countCurrentVehicles(@Param("parkingLotId") Long parkingLotId);

    @Select("SELECT COALESCE(SUM(actual_fee), 0) FROM parking_record WHERE parking_lot_id = #{parkingLotId} AND entry_time >= #{startTime} AND payment_status = 1")
    Double getTodayRevenue(@Param("parkingLotId") Long parkingLotId, @Param("startTime") LocalDateTime startTime);
}