package com.univ.grade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 大学成绩管理系统 启动类
 */
@SpringBootApplication
@MapperScan("com.univ.grade.mapper")
public class GradeApplication {

    public static void main(String[] args) {
        SpringApplication.run(GradeApplication.class, args);
        System.out.println("大学成绩管理系统后端启动成功，接口地址: http://localhost:8080/api");
    }
}

