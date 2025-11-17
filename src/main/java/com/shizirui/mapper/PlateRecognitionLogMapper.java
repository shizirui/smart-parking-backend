package com.shizirui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shizirui.pojo.entity.PlateRecognitionLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PlateRecognitionLogMapper extends BaseMapper<PlateRecognitionLog> {

    @Select("SELECT * FROM plate_recognition_log WHERE camera_id = #{cameraId} ORDER BY recognition_time DESC LIMIT 100")
    List<PlateRecognitionLog> findByCameraIdOrderByRecognitionTimeDesc(@Param("cameraId") String cameraId);
}
