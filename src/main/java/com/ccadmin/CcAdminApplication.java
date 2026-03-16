package com.ccadmin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CcAdmin Application - 用户管理系统主类
 *
 * @author ccadmin
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.ccadmin.mapper")
public class CcAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(CcAdminApplication.class, args);
    }
}