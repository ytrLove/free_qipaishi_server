package com.qipaishi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.qipaishi.mapper")
public class QipaishiApplication {

    public static void main(String[] args) {
        SpringApplication.run(QipaishiApplication.class, args);
    }
}
