package cn.edu.gdc.wangshijie20232033205_library;   // 包声明：项目根包，用于 Spring 扫描所有子包

import org.springframework.boot.SpringApplication;              // 导入 Spring Boot 启动器
import org.springframework.boot.autoconfigure.SpringBootApplication;  // 导入启动类注解

/**
 * 智能图书借阅小助手 启动类
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@SpringBootApplication                        // 核心注解：开启自动配置 + 组件扫描 + 内嵌服务器
public class Wangshijie20232033205LibraryApplication {   // 项目启动入口类

    public static void main(String[] args) {              // Java 程序主入口方法
        SpringApplication.run(Wangshijie20232033205LibraryApplication.class, args);  // 启动 Spring Boot 容器并运行
    }
}