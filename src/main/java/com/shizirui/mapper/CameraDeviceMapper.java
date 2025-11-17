package com.shizirui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shizirui.pojo.entity.CameraDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CameraDeviceMapper extends BaseMapper<CameraDevice> {

    @Select("SELECT * FROM camera_device WHERE camera_id = #{cameraId}")
    CameraDevice findByCameraId(@Param("cameraId") String cameraId);

    @Select("SELECT * FROM camera_device WHERE parking_lot_id = #{parkingLotId}")
    List<CameraDevice> findByParkingLotId(@Param("parkingLotId") Long parkingLotId);
}