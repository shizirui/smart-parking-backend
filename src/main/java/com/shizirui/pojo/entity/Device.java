package com.shizirui.pojo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Device {

    private Integer deviceId;

    private String type;     // camera / sensor

    private String location;

    private String status;   // online / offline

    private LocalDateTime createdAt;

}