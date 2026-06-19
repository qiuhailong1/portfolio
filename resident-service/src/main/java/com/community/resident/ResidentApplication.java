package com.community.resident;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.community.common.feign")
@EnableDiscoveryClient
@MapperScan("com.community.resident.mapper")
public class ResidentApplication {
    public static void main(String[] args) {
        SpringApplication.run(ResidentApplication.class, args);
    }
}