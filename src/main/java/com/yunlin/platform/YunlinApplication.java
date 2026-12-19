package com.yunlin.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.yunlin.platform.mapper")
public class YunlinApplication {

    public static void main(String[] args) {
        SpringApplication.run(YunlinApplication.class, args);
    }

}
