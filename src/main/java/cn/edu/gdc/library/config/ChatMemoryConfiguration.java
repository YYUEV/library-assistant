package cn.edu.gdc.wangshijie20232033205_library.config;   // 包声明：放在 config 配置包下

import org.springframework.ai.chat.memory.ChatMemory;                       // 导入 ChatMemory 记忆接口
import org.springframework.ai.chat.memory.MessageWindowChatMemory;          // 导入窗口记忆实现类
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;  // 导入 JDBC 记忆仓库
import org.springframework.context.annotation.Bean;                          // 导入 Bean 注解
import org.springframework.context.annotation.Configuration;                 // 导入配置类注解

/**
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@Configuration                                     // 标记这是一个 Spring 配置类
public class ChatMemoryConfiguration {             // 定义 ChatMemory 配置类

    @Bean                                          // 声明一个 Spring 管理的 Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository chatMemoryRepository) {  // 注入 JDBC 记忆仓库
        // 窗口记忆：最近 30 条消息，底层通过 JDBC 持久化到 MySQL
        return MessageWindowChatMemory.builder()    // 构建窗口记忆对象
                .chatMemoryRepository(chatMemoryRepository)  // 绑定 JDBC 仓库（存到 MySQL）
                .maxMessages(30)                    // 每个会话最多保留最近 30 条消息
                .build();                           // 完成构建并返回
    }
}