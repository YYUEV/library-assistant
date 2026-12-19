package cn.edu.gdc.wangshijie20232033205_library.service.impl;   // 包声明：放在 service 的 impl 实现包下

import cn.edu.gdc.wangshijie20232033205_library.entity.BorrowInfo;         // 导入借阅记录实体
import cn.edu.gdc.wangshijie20232033205_library.mapper.BorrowInfoMapper;   // 导入借阅 Mapper
import cn.edu.gdc.wangshijie20232033205_library.service.BorrowInfoService; // 导入借阅服务接口
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;  // 导入条件构造器（SQL 条件）
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;        // 导入 MyBatis-Plus 服务实现类
import org.springframework.ai.tool.annotation.Tool;                        // 导入 @Tool 注解（大模型可调用）
import org.springframework.ai.tool.annotation.ToolParam;                   // 导入 @ToolParam 注解（参数描述）
import org.springframework.stereotype.Service;                             // 导入 Service 注解

import java.time.LocalDateTime;   // 导入本地时间类（记录借阅时间）
import java.util.List;            // 导入 List 集合

/**
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@Service                                                          // 标记为 Spring 业务组件
public class BorrowInfoServiceImpl extends ServiceImpl<BorrowInfoMapper, BorrowInfo> implements BorrowInfoService {  // 继承泛型实现类并实现接口

    // 一句话借书：新增借阅记录
    @Tool(description = "根据借阅人姓名和书名借书，将借阅记录保存到数据库")   // 声明为大模型可调用工具
    public String borrowBook(@ToolParam(description = "借阅人姓名，不能为空") String name,    // 工具参数：借阅人姓名
                             @ToolParam(description = "书名，不能为空") String bookName) {   // 工具参数：书名
        BorrowInfo borrowInfo = new BorrowInfo();               // 创建借阅记录对象
        borrowInfo.setName(name);                               // 设置借阅人姓名
        borrowInfo.setBookName(bookName);                       // 设置书名
        borrowInfo.setBorrowTime(LocalDateTime.now());          // 设置借阅时间为当前时刻

        boolean result = this.save(borrowInfo);                 // 用 MyBatis-Plus 新增记录到数据库
        return result ? "借书成功：" + bookName : "借书失败，请稍后再试";  // 按结果返回成功/失败
    }

    // 一句话还书：删除对应的借阅记录
    @Tool(description = "根据借阅人姓名和书名还书，删除对应的借阅记录")   // 声明为大模型可调用工具
    public String returnBook(@ToolParam(description = "借阅人姓名，不能为空") String name,   // 工具参数：借阅人姓名
                             @ToolParam(description = "书名，不能为空") String bookName) {  // 工具参数：书名
        boolean result = this.remove(                           // 从数据库删除记录
                new LambdaQueryWrapper<BorrowInfo>()            // 创建条件构造器
                        .eq(BorrowInfo::getName, name)          // 条件是：姓名等于传入姓名
                        .eq(BorrowInfo::getBookName, bookName));  // 且：书名等于传入书名
        return result ? "还书成功：" + bookName : "未查询到该借阅记录，请确认姓名和书名";  // 按结果返回成功/失败
    }

    // 一句话查询：查某人的所有借阅信息
    @Tool(description = "根据借阅人姓名查询该用户的所有借阅信息")   // 声明为大模型可调用工具
    public String queryBorrows(@ToolParam(description = "借阅人姓名，不能为空") String name) {  // 工具参数：借阅人姓名
        List<BorrowInfo> list = this.lambdaQuery()              // 用 MyBatis-Plus 链式查询
                .eq(BorrowInfo::getName, name)                  // 按姓名过滤
                .list();                                        // 得到该用户的借阅记录列表
        if (list.isEmpty()) {                                   // 若没有借阅记录
            return "暂未查询到借阅记录，请稍候再试";               // 返回提示
        }
        StringBuilder sb = new StringBuilder();                 // 拼接结果文本
        for (BorrowInfo b : list) {                             // 遍历每条借阅记录
            sb.append("《").append(b.getBookName()).append("》 借阅时间：")  // 加上书名
                    .append(b.getBorrowTime()).append("\n");    // 加上借阅时间并换行
        }
        return sb.toString();                                   // 返回完整借阅列表
    }
}