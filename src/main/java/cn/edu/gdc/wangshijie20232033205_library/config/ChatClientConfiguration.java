package cn.edu.gdc.wangshijie20232033205_library.config;   // 包声明：放在 config 配置包下

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;     // 导入通义千问 DashScope 模型类
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;   // 导入 DashScope 采样参数类（温度/采样等）
import org.springframework.ai.chat.client.ChatClient;              // 导入 Spring AI 的 ChatClient（对话统一入口）
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;  // 导入记忆顾问（多轮对话记忆）
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;         // 导入安全顾问（敏感词过滤）
import org.springframework.ai.chat.memory.ChatMemory;             // 导入 ChatMemory 记忆接口
import org.springframework.beans.factory.annotation.Autowired;    // 导入依赖注入注解
import org.springframework.beans.factory.annotation.Value;        // 导入属性注入注解
import org.springframework.context.annotation.Bean;               // 导入 Bean 注解（声明容器对象）
import org.springframework.context.annotation.Configuration;      // 导入配置类注解
import org.springframework.core.io.Resource;                      // 导入资源类（读取 .st 提示词文件）

import java.util.List;                                            // 导入 List 集合

/**
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@Configuration                                    // 标记这是一个 Spring 配置类
public class ChatClientConfiguration {            // 定义 ChatClient 配置类

    @Autowired                                    // 自动注入
    DashScopeChatModel dashScopeChatModel;        // 注入 DashScope 大模型对象

    @Autowired                                    // 自动注入
    ChatMemory chatMemory;                        // 注入记忆对象（用于多轮对话记忆）

    @Value("classpath:files/systemPrompt.st")     // 从 classpath 读取提示词文件
    Resource systemPrompt;                        // 系统提示词资源对象

    @Bean                                         // 声明一个 Spring 管理的 Bean
    public ChatClient chatClient() {              // 创建 ChatClient 对象（对话核心入口）
        // 敏感词后期可以从数据库或配置文件读取
        List<String> words = List.of(             // 定义敏感词列表
                "装逼", "草泥马", "特么的", "撕逼", "傻逼", "绿茶婊", "你妈的", "表砸",   // 敏感词：低俗类
                "妈蛋", "逗比", "我靠", "碧莲", "碧池", "然并卵", "日了狗", "屁民",       // 敏感词：低俗类
                "吃翔", "你妹", "滚粗", "性生活", "性交", "生殖器",                       // 敏感词：低俗类
                "ISIS", "基地组织", "赌球", "赌博平台", "冰毒", "海洛因",                 // 敏感词：违法类
                "吸食毒品", "注射毒品", "壮阳", "丰胸");                                // 敏感词：违禁类

        SafeGuardAdvisor safeGuardAdvisor = SafeGuardAdvisor.builder()   // 构建安全顾问
                .sensitiveWords(words)                                    // 设置敏感词
                .failureResponse("你好，这个问题我暂时无法回答，让我们换个话题再聊聊吧")  // 命中敏感词时的固定回复
                .build();                                                 // 完成构建

        // 记忆顾问：同一 CONVERSATION_ID 自动读写对话历史
        PromptChatMemoryAdvisor promptChatMemoryAdvisor =                // 构建记忆顾问
                PromptChatMemoryAdvisor.builder(chatMemory).build();     // 用 ChatMemory 构建，实现多轮记忆

        return ChatClient.builder(dashScopeChatModel)   // 用大模型构建 ChatClient
                // 【核心修复】把采样参数硬编码进 ChatClient，优先级高于 yml 的 multi-model 选项，
                // 直接压住随机性，杜绝“转述工具结果时打碎句子/乱码”的高熵输出
                .defaultOptions(DashScopeChatOptions.builder()
                        .withTemperature(0.7)   // 温度压到 0.7
                        .withTopP(0.8)          // 收紧候选集：减少低概率怪异 token
                        .build())
                .defaultSystem(systemPrompt)            // 设置默认系统提示词（角色设定）
                .defaultAdvisors(safeGuardAdvisor, promptChatMemoryAdvisor)  // 挂载两个顾问：安全+记忆
                .build();                               // 完成 ChatClient 构建并返回
    }
}