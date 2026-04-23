package com.example.usermanagement;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 用户管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.example.usermanagement.mapper")
public class UserManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserManagementApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  用户管理系统启动成功！");
        System.out.println("==============================================");
        System.out.println("  接口文档地址: http://localhost:8080/swagger-ui.html");
        System.out.println("  API文档地址: http://localhost:8080/api-docs");
        System.out.println("==============================================");
    }
}
