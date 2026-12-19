package cn.edu.gdc.wangshijie20232033205_library;   // 包声明:主类所在根包

import org.junit.jupiter.api.Test;   // 导入 JUnit 5 @Test 注解
import org.springframework.boot.test.context.SpringBootTest;   // 导入 Spring Boot 测试注解

@SpringBootTest   // 启动完整 Spring 上下文进行测试
class Wangshijie20232033205LibraryApplicationTests {   // 主启动类的默认测试类

    @Test   // 标记为测试方法
    void contextLoads() {   // 空测试方法:仅验证 Spring 容器能否成功启动,不加载即失败
    }

}