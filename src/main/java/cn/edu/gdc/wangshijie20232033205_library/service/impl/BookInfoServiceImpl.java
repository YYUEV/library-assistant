package cn.edu.gdc.wangshijie20232033205_library.service.impl;   // 包声明：放在 service 的 impl 实现包下

import cn.edu.gdc.wangshijie20232033205_library.entity.BookInfo;         // 导入图书实体
import cn.edu.gdc.wangshijie20232033205_library.mapper.BookInfoMapper;   // 导入图书 Mapper
import cn.edu.gdc.wangshijie20232033205_library.service.BookInfoService; // 导入图书服务接口
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;  // 导入条件构造器（SQL 条件）
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;        // 导入 MyBatis-Plus 服务实现类
import org.springframework.ai.tool.annotation.Tool;                        // 导入 @Tool 注解（大模型可调用）
import org.springframework.ai.tool.annotation.ToolParam;                   // 导入 @ToolParam 注解（参数描述）
import org.springframework.stereotype.Service;                             // 导入 Service 注解

import java.util.List;                                                     // 导入 List 集合

/**
 * 图书库存服务：对应 book_info 表
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@Service                                                 // 标记为 Spring 业务组件
public class BookInfoServiceImpl extends ServiceImpl<BookInfoMapper, BookInfo>   // 继承泛型服务实现类
        implements BookInfoService {                     // 实现图书服务接口

    /**
     * 一句话查书目/库存：根据书名查询图书馆有哪些可借的书
     * 不传书名或传空，默认返回全部书目；传了书名就按书名模糊搜索
     */
    @Tool(description = "根据书名查询图书馆的图书库存。keyword 为空时返回全部可借书目及剩余数量；传入书名时返回该书的库存情况",
            returnDirect = true)
    public String queryBooks(
            @ToolParam(description = "书名关键词，可为空，用于模糊搜索", required = false) String keyword) {  // 工具参数：书名关键词（可空）

        LambdaQueryWrapper<BookInfo> wrapper = new LambdaQueryWrapper<>();   // 创建条件构造器
        if (keyword != null && !keyword.trim().isEmpty()) {                  // 若关键词不为空
            wrapper.like(BookInfo::getBookName, keyword.trim());              // 按书名模糊匹配
        }
        wrapper.orderByAsc(BookInfo::getId);                                  // 按 ID 升序排列
        List<BookInfo> list = this.list(wrapper);                             // 执行查询，得到图书列表

        if (list.isEmpty()) {                                                 // 若没有查到
            return "暂未找到相关图书，您可以换个书名再试试。";                    // 返回提示
        }

        StringBuilder sb = new StringBuilder("查询到的图书库存如下：");
        for (BookInfo b : list) {
            sb.append("《").append(b.getBookName()).append("》剩").append(b.getStock())
                    .append("本、共").append(b.getTotal()).append("本；");
        }
        return sb.toString();                                              // 返回完整库存列表
    }
}