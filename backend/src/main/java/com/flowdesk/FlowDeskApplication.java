package com.flowdesk;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@MapperScan("com.flowdesk.mapper")
@EnableCaching
@EnableMethodSecurity
public class FlowDeskApplication {
    public static void main(String[] args) {
        SpringApplication.run(FlowDeskApplication.class, args);
    }
}
