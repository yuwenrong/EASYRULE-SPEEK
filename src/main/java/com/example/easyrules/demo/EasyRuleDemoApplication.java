package com.example.easyrules.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Easy Rules 演示项目启动类
 * 
 * 本项目演示了 Easy Rules 规则引擎的多种使用场景：
 * 1. 基础规则演示 - Hello World
 * 2. 年龄验证规则
 * 3. 购物折扣计算
 * 4. 信用评分系统
 * 5. 规则组合与优先级
 */
@SpringBootApplication
public class EasyRuleDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasyRuleDemoApplication.class, args);
        System.out.println("========================================");
        System.out.println("Easy Rules Demo 启动成功！");
        System.out.println("访问 http://localhost:8080 查看演示");
        System.out.println("========================================");
    }
}
