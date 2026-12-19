package cn.edu.gdc.wangshijie20232033205_library;   // 包声明:学号命名的包路径(项目\测试类根包)

import cn.edu.gdc.wangshijie20232033205_library.entity.BorrowInfo;   // 导入借阅记录实体类
import cn.edu.gdc.wangshijie20232033205_library.service.BorrowInfoService;   // 导入借阅服务接口
import org.junit.jupiter.api.Test;   // 导入 JUnit 5 的 @Test 注解(标识测试方法)
import org.springframework.beans.factory.annotation.Autowired;   // 导入 Spring 的依赖注入注解 @Autowired
import org.springframework.boot.test.context.SpringBootTest;   // 导入 Spring Boot 测试注解

import java.time.LocalDateTime;   // 导入日期时间类
import java.time.format.DateTimeFormatter;   // 导入日期时间格式化器(用于解析字符串时间)

/**
 * 简单的数据层测试:验证 BorrowInfo 借阅记录能成功保存进数据库
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@SpringBootTest   // 启动完整 Spring 容器来做测试(能注入真实 Bean)
public class TestBorrowInfo {   // 测试类声明

    @Autowired   // 自动注入 BorrowInfoService 的实现
    BorrowInfoService borrowInfoService;   // 借阅服务(包自动生成 CRUD)

    @Test   // 标记为测试方法(JUnit 会自动执行)
    public void testSave() {   // 测试方法:验证新增借阅记录
        BorrowInfo borrowInfo = new BorrowInfo();   // 新建借阅记录对象
        borrowInfo.setName("小王");   // 设置借阅人姓名=小王
        borrowInfo.setBookName("Java编程思想");   // 设置书名=Java编程思想
        LocalDateTime localDateTime = LocalDateTime.parse(   // 解析字符串为日期时间对象
                "2026-10-01 12:00:00",   // 要解析的时间字符串
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));   // 指定解析格式:年-月-日 时:分:秒
        borrowInfo.setBorrowTime(localDateTime);   // 设置借书时间=解析出的时间

        boolean result = borrowInfoService.save(borrowInfo);   // 调用 MyBatis-Plus 通用 save 方法插入数据库,返回是否成功
        System.out.println(result);   // 打印保存结果(true=成功)
    }
}