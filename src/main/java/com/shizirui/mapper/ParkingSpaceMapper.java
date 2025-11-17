package com.shizirui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shizirui.pojo.entity.ParkingSpace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface ParkingSpaceMapper extends BaseMapper<ParkingSpace> {

    @Select("SELECT * FROM parking_space WHERE parking_lot_id = #{parkingLotId} AND status = #{status} LIMIT 1")
    ParkingSpace findFirstByParkingLotIdAndStatus(@Param("parkingLotId") Long parkingLotId, @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM parking_space WHERE parking_lot_id = #{parkingLotId} AND status = 0")
    int countAvailableSpaces(@Param("parkingLotId") Long parkingLotId);

    @Select("SELECT * FROM parking_space WHERE parking_lot_id = #{parkingLotId}")
    List<ParkingSpace> findByParkingLotId(@Param("parkingLotId") Long parkingLotId);
}