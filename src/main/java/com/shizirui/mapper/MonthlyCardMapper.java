package com.shizirui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shizirui.pojo.entity.MonthlyCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MonthlyCardMapper extends BaseMapper<MonthlyCard> {

    @Select("SELECT * FROM monthly_card WHERE vehicle_id = #{vehicleId} AND parking_lot_id = #{parkingLotId} AND status = 1 AND end_time >= #{now} LIMIT 1")
    MonthlyCard findActiveCardByVehicleAndParkingLot(
            @Param("vehicleId") Long vehicleId,
            @Param("parkingLotId") Long parkingLotId,
            @Param("now") LocalDateTime now);

    @Select("SELECT * FROM monthly_card WHERE user_id = #{userId}")
    List<MonthlyCard> findByUserId(@Param("userId") Long userId);
}