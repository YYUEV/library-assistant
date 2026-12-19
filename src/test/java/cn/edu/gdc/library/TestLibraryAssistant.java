package cn.edu.gdc.wangshijie20232033205_library;   // 包声明:根包

import cn.edu.gdc.wangshijie20232033205_library.service.impl.BorrowInfoServiceImpl;   // 导入借阅服务实现类(提供 @Tool 工具方法)
import org.junit.jupiter.api.Test;   // 导入 JUnit 5 测试注解
import org.springframework.ai.chat.client.ChatClient;   // 导入 Spring AI 聊天客户端(核心调用入口)
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;   // 导入"对话记忆"顾问(把历史上下文注入提示词)
import org.springframework.ai.chat.memory.ChatMemory;   // 导入记忆接口(会话记忆读写)
import org.springframework.beans.factory.annotation.Autowired;   // 导入依赖注入注解
import org.springframework.beans.factory.annotation.Value;   // 导入属性/资源注入注解
import org.springframework.boot.SpringApplication;   // 导入 SpringApplication(用于手动启动容器)
import org.springframework.boot.test.context.SpringBootTest;   // 导入测试注解
import org.springframework.context.ConfigurableApplicationContext;   // 导入容器上下文类型(可关闭)
import org.springframework.core.io.Resource;   // 导入 Spring 资源抽象(用来读取 classpath 下的文件)
import java.nio.charset.StandardCharsets;   // 导入字符集常量UTF-8
import java.util.List;   // 导入 List 集合
import java.util.Scanner;   // 导入 Scanner(控制台键盘输入)

/**
 * 对话测试类:验证"一句话"借书/还书/查询 的多轮对话 + 记忆功能
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@SpringBootTest   // 启动完整 Spring 容器做测试
public class TestLibraryAssistant {   // 测试类

    @Autowired   // 注入配置好的 ChatClient
    ChatClient chatClient;

    @Autowired   // 注入对话记忆组件
    ChatMemory chatMemory;

    @Autowired   // 注入借阅服务实现(其方法被 @Tool 标记,可被模型调用)
    BorrowInfoServiceImpl borrowInfoServiceImpl;

    @Value("classpath:files/systemPrompt.st")   // 注入 classpath 下的系统提示词文件
    Resource systemPrompt;

    // 测试：一句话借书（多轮对话）
    @Test
    public void testBorrowTwoRound() throws Exception {   // 多轮借书测试(会抛IO异常)
        String promptText = new String(systemPrompt.getInputStream().readAllBytes(), StandardCharsets.UTF_8);   // 读取提示词文件内容为UTF-8字符串
        PromptChatMemoryAdvisor advisor = PromptChatMemoryAdvisor.builder(chatMemory).build();   // (此变量未实际使用)构建记忆顾问

        // ---------- 第1轮：用户提出借书 ----------
        // 注意：全程用同一个 CONVERSATION_ID：wang001,这样记忆才能共享同一对话
        String r1 = chatClient.prompt()   // 发起一次提示
                .system(promptText)   // 设置系统角色提示词
                .advisors(s -> s.param(ChatMemory.CONVERSATION_ID, "wang001"))   // 指定会话ID=wang001(记忆归属)
                .user("我要借《Java编程思想》")   // 用户第一句话
                .tools(borrowInfoServiceImpl)   // 挂载可调用的工具(借书/还书/查询)
                .call().content();   // 同步调用并取返回文本
        System.out.println("第1轮 用户说[我要借] >>> 模型回：" + r1);   // 打印模型回复

        // ---------- 第2轮：用户报上名字 ----------
        String r2 = chatClient.prompt()
                .system(promptText)   // 同系统提示词
                .advisors(s -> s.param(ChatMemory.CONVERSATION_ID, "wang001"))   // 同一会话ID,模型能看到第一轮说的话
                .user("我叫小王")   // 用户报姓名
                .tools(borrowInfoServiceImpl)
                .call().content();
        System.out.println("第2轮 用户说[我叫小王] >>> 模型回：" + r2);

        // ---------- 第3轮：用户确认 ----------
        String r3 = chatClient.prompt()
                .system(promptText)
                .advisors(s -> s.param(ChatMemory.CONVERSATION_ID, "wang001"))   // 继续同一会话ID
                .user("是的，我确认")   // 用户最终确认
                .tools(borrowInfoServiceImpl)
                .call().content();
        System.out.println("第3轮 用户说[我确认] >>> 模型回：" + r3);
    }

    // 多轮对话：一句话还书（方法B）
    @Test
    public void testReturnTwoRound() {   // 不再手写多个 user() 调用,改用循环
        List<String> inputs = List.of(   // 预置三句话(模拟同一对话的连续输入)
                "你好，我是小王",
                "我要还《Java编程思想》这本书",
                "对，我确定要还，请执行吧"
        );
        for (String input : inputs) {   // 遍历每一句
            String response = chatClient.prompt()
                    .user(input)   // 当前这句作为用户输入
                    .tools(borrowInfoServiceImpl)       // 挂载工具(变量名修正)
                    .advisors(s -> s.param(ChatMemory.CONVERSATION_ID, "wang002"))   // 会话ID=wang002(还书独立对话)
                    .call().content();   // 调用并取回复
            System.out.println("用户输入：" + input);   // 打印本轮输入
            System.out.println("助手回复：" + response);   // 打印本轮回复
            System.out.println("-------------------------------");   // 分隔线
        }
    }

    // 多轮对话：一句话查询借阅信息（方法B）
    @Test
    public void testQueryTwoRound() {   // 查询借阅的多轮测试
        List<String> inputs = List.of(   // 预置两句
                "你好，我是小王",
                "帮我查一下我借了哪些书"
        );
        for (String input : inputs) {   // 逐句调用
            String response = chatClient.prompt()
                    .user(input)
                    .tools(borrowInfoServiceImpl)       // 变量名修正
                    .advisors(s -> s.param(ChatMemory.CONVERSATION_ID, "wang003"))   // 会话ID=wang003(查询独立对话)
                    .call().content();
            System.out.println("用户输入：" + input);
            System.out.println("助手回复：" + response);
            System.out.println("-------------------------------");
        }
    }

    /**
     * 控制台交互入口：一问一答（代替 @Test 的交互测试,避免 JUnit 挡输入）
     * @author WangShiJie
     * @version 1.0.0
     */
    public class TestInteractiveMain {   // 嵌套类:主方法入口(运行它做控制台对话)

        public static void main(String[] args) {   // Java 程序入口
            // 启动 Spring 容器,拿到配置好的 ChatClient
            ConfigurableApplicationContext ctx =   // 手动启动并持有容器上下文
                    SpringApplication.run(TestInteractiveMain.class, args);

            ChatClient chatClient = ctx.getBean(ChatClient.class);   // 从容器取 ChatClient Bean
            BorrowInfoServiceImpl service = ctx.getBean(BorrowInfoServiceImpl.class);   // 取借阅服务实现

            String conversationId = "wang004";  // 整段对话复用同一会话 ID(记忆打通)

            System.out.println("===== 智能图书借阅小助手已上线，输入内容开始对话 =====");   // 欢迎语
            System.out.println("提示：输入 exit / quit / 再见 退出");   // 退出提示

            Scanner scanner = new Scanner(System.in);   // 创建键盘输入扫描器
            while (true) {   // 无限循环,直到用户退出
                System.out.print("你>> ");   // 提示符
                if (!scanner.hasNextLine()) break;   // 无输入(如Ctrl+D)则退出
                String input = scanner.nextLine().trim();   // 读一行并去除首尾空格
                if (input.isEmpty()) continue;   // 空输入跳过
                if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")
                        || input.contains("再见")) {   // 命中退出关键词(忽略大小写/含"再见")
                    System.out.println("助手>> 好的，再见！欢迎随时回来借书～");   // 礼貌道别
                    break;   // 结束循环
                }

                String response = chatClient.prompt()   // 调用模型
                        .user(input)   // 用户输入
                        .tools(service)   // 挂载工具
                        .advisors(s -> s.param(ChatMemory.CONVERSATION_ID, conversationId))   // 同一会话ID保记忆
                        .call().content();   // 取回复
                System.out.println("助手>> " + response);   // 打印回复
                System.out.println();   // 空行
            }
            scanner.close();   // 关闭扫描器
            ctx.close();   // 关闭 Spring 容器(释放资源)
        }

    }
}