# 智能图书借阅小助手

基于 Spring Boot 3 + Spring AI + 阿里云百炼大模型 + MyBatis-Plus + MySQL 的智能图书借阅系统。

## 功能
- 自然语言查询图书库存
- 借书 / 还书 / 查询个人借阅记录（AI Tool Calling 调用后端业务）
- 多轮对话记忆（JDBC 持久化到 MySQL）
- 敏感词过滤与系统提示词约束
- 原生 HTML/CSS/JS 聊天界面，支持多会话、语音输入、语音播报

## 技术栈
- Java 17
- Spring Boot 3.5.15
- Spring AI + DashScope
- MyBatis-Plus
- MySQL 8.0

## 启动方式
1. 配置环境变量 `ALI_API_KEY`
2. 创建 MySQL 数据库 `library_assistant`
3. 导入 `book_info`、`borrow_info` 表，`SPRING_AI_CHAT_MEMORY` 会自动建表
4. 修改 `application.properties` 数据库账号密码
5. 启动 `Wangshijie20232033205LibraryApplication`
6. 访问 `http://localhost:9090/index.html`
