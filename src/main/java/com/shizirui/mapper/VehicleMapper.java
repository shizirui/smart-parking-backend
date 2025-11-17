package com.shizirui.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shizirui.pojo.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {

    @Select("SELECT * FROM vehicle WHERE plate_number = #{plateNumber} AND status = 1")
    Vehicle findByPlateNumber(@Param("plateNumber") String plateNumber);

    @Select("SELECT * FROM vehicle WHERE user_id = #{userId} AND status = 1")
    List<Vehicle> findByUserId(@Param("userId") Long userId);
}