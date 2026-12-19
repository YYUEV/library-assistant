package cn.edu.gdc.wangshijie20232033205_library.controller;  // 包声明：放在 controller 控制层包下

import cn.edu.gdc.wangshijie20232033205_library.service.impl.BookInfoServiceImpl;    // 导入图书库存服务实现类（含 @Tool 查书目工具）
import cn.edu.gdc.wangshijie20232033205_library.service.impl.BorrowInfoServiceImpl;  // 导入借阅服务实现类（含 @Tool 借书/还书/查询工具）
import org.springframework.ai.chat.client.ChatClient;          // 导入 Spring AI 聊天客户端（对话统一调用入口）
import org.springframework.ai.chat.memory.ChatMemory;          // 导入 ChatMemory 常量（提供 CONVERSATION_ID 会话ID键名）
import org.springframework.http.MediaType;                     // 导入媒体类型（用于声明 SSE 响应类型）
import org.springframework.web.bind.annotation.*;              // 导入 Web 注解（@RestController/@PostMapping/@RequestBody 等）
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;  // 导入 SSE 输出对象（实现流式响应/打字机效果）

import java.io.IOException;               // 导入 IO 异常（捕获 SSE 发送失败）
import java.util.Map;                     // 导入 Map（接收前端 JSON 请求体、返回 JSON）
import java.util.concurrent.ExecutorService;  // 导入线程池接口（处理异步 SSE 任务）
import java.util.concurrent.Executors;    // 导入线程池工厂（创建固定大小线程池）

@RestController                          // 标记为 REST 控制器（方法返回值自动转 JSON）
@RequestMapping("/api")                  // 所有接口统一前缀 /api
public class ChatController {            // 定义聊天控制器类

    private final ChatClient chatClient;                        // 对话核心对象（发起模型对话）
    private final BorrowInfoServiceImpl borrowInfoServiceImpl;  // 借阅服务实现（挂载到工具供模型调用）
    private final BookInfoServiceImpl bookInfoServiceImpl;      // 图书库存服务实现（挂载到工具供模型调用）

    // 线程池：为每个 SSE 流式请求分配一条异步线程，避免阻塞主请求线程
    private final ExecutorService sseExecutor = Executors.newFixedThreadPool(8);  // 固定 8 线程的池

    // 构造函数：Spring 自动注入三个依赖对象
    public ChatController(ChatClient chatClient,                         // 注入对话客户端
                          BorrowInfoServiceImpl borrowInfoServiceImpl,  // 注入借阅服务
                          BookInfoServiceImpl bookInfoServiceImpl) {    // 注入图书服务
        this.chatClient = chatClient;                       // 赋值给成员变量
        this.borrowInfoServiceImpl = borrowInfoServiceImpl; // 赋值给成员变量
        this.bookInfoServiceImpl = bookInfoServiceImpl;     // 赋值给成员变量
    }

    /**
     * 普通（非流式）对话接口：一次性返回完整回复
     * 请求体形如：{ "message": "有哪些书可借", "conversationId": "xxxx" }
     */
    @PostMapping("/chat")                                  // 映射 POST /api/chat
    public Map<String, String> chat(@RequestBody Map<String, String> body) {  // 接收前端 JSON 请求体
        return Map.of("reply", callModel(body));           // 调用 callModel 拿干净回复，包装成 {"reply":...} 返回
    }

    /**
     * 流式对话接口（SSE）：拿到完整干净回复后逐字推送，实现前端打字机效果
     * 关键：内部仍走同步 callModel()，与测试类同一链路，避免流式加工导致的乱码
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)  // 映射 POST /api/chat/stream，输出 SSE 流
    public SseEmitter chatStream(@RequestBody Map<String, String> body) {  // 接收前端 JSON 请求体
        SseEmitter emitter = new SseEmitter(0L);           // 创建 SSE 输出对象，0L = 不自动超时
        sseExecutor.execute(() -> {                        // 在异步线程池中执行（不阻塞主线程）
            try {
                String reply = callModel(body);            // 同步拿到完整无乱码的回复（与测试类同链路）
                for (int i = 0; i < reply.length(); i++) { // 逐字符遍历回复文本
                    emitter.send(SseEmitter.event().data(reply.substring(i, i + 1)));  // 每次把单个字符作为一个 data 事件推送
                    Thread.sleep(18);                      // 每字间隔 18 毫秒，模拟打字机节奏
                }
                emitter.send(SseEmitter.event().data("[DONE]"));  // 推送结束标记，前端判断终止
                emitter.complete();                        // 正常关闭 SSE 连接
            } catch (Exception e) {                        // 捕获运行异常
                e.printStackTrace();                       // 打印堆栈到后端日志
                try {
                    emitter.send(SseEmitter.event().data("出错了：" + e.getMessage() + "，请查看后端日志"));  // 把错误信息推给前端
                } catch (IOException ignored) {            // 推送错误信息本身失败时
                }
                emitter.complete();                        // 关闭 SSE 连接
            }
        });
        return emitter;                                    // 立即返回 SSE 对象给前端（前端开始监听）
    }

    /**
     * 核心：调用模型并返回最终文本
     * 与测试类完全一致：同步 .call()，工具结果通过 returnDirect 直通，不再回传模型二次加工，杜绝乱码
     */
    private String callModel(Map<String, String> body) {   // 从请求体提取参数并调用模型
        String userMessage = body.getOrDefault("message", "");         // 取出用户输入（默认空串）
        String conversationId = body.getOrDefault("conversationId", "default");  // 取出会话ID（默认 default，记忆按此隔离）

        String reply = chatClient.prompt()                 // 发起一次对话请求
                .user(userMessage)                         // 放入用户消息
                .tools(borrowInfoServiceImpl, bookInfoServiceImpl)   // 挂载两个工具（借阅+图书），供模型按需调用
                .advisors(s -> s.param(ChatMemory.CONVERSATION_ID, conversationId))  // 设置会话ID，让记忆顾问按此读写历史
                .call()                                    // 同步调用模型（等待完整结果返回）
                .content();                                // 取出回复文本
        return reply == null ? "" : reply;                 // 防止空指针：回复为空时返回空串
    }
}