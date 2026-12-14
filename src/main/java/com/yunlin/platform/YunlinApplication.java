package com.yunlin.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.yunlin.platform.mapper")
public class YunlinApplication {

    public static void main(String[] args) {
        SpringApplication.run(YunlinApplication.class, args);
    }

}
