package com.community.announcement;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.community.common.feign")
@EnableDiscoveryClient
@MapperScan("com.community.announcement.mapper")
public class AnnouncementApplication {
    public static void main(String[] args) {
        SpringApplication.run(AnnouncementApplication.class, args);
    }
}