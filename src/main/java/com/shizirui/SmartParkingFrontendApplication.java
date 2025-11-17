package com.shizirui;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 智慧停车系统启动类
 */
@SpringBootApplication
@MapperScan("com.shizirui.mapper")
public class SmartParkingFrontendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartParkingFrontendApplication.class, args);
        System.out.println("========================================");
        System.out.println("智慧停车系统启动成功!");
        System.out.println("API文档: http://localhost:8088/swagger-ui/index.html");
        System.out.println("API JSON: http://localhost:8088/v3/api-docs");
        System.out.println("========================================");
    }
}