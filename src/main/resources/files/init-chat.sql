-- ============================================================
-- Spring AI ChatMemory 记忆持久化建表脚本
-- 启动时由 initialize-schema=always 自动执行
-- ============================================================
CREATE TABLE IF NOT EXISTS SPRING_AI_CHAT_MEMORY (   -- 创建记忆表（若不存在）
    `conversation_id` VARCHAR(36) NOT NULL,          -- 会话ID：区分不同用户的对话
    `content` TEXT NOT NULL,                         -- 消息内容
    `type` ENUM('USER', 'ASSISTANT', 'SYSTEM', 'TOOL') NOT NULL,  -- 消息角色：用户/助手/系统/工具
    `timestamp` TIMESTAMP NOT NULL,                  -- 消息时间戳
    INDEX `SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_TIMESTAMP_IDX` (`conversation_id`, `timestamp`)  -- 索引：按会话和时间快速检索
    );