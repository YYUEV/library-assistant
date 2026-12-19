package cn.edu.gdc.wangshijie20232033205_library.entity;   // 包声明：放在 entity 实体包下

import com.baomidou.mybatisplus.annotation.IdType;         // 导入主键类型枚举
import com.baomidou.mybatisplus.annotation.TableId;        // 导入主键注解
import com.baomidou.mybatisplus.annotation.TableName;      // 导入表名注解
import lombok.AllArgsConstructor;                          // 导入全参构造注解（Lombok）
import lombok.Data;                                        // 导入 getter/setter 注解（Lombok）
import lombok.NoArgsConstructor;                           // 导入无参构造注解（Lombok）
import java.time.LocalDateTime;                            // 导入本地时间类

/**
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@Data                     // Lombok：自动生成 getter、setter、toString 等方法
@AllArgsConstructor       // Lombok：生成全参数构造方法
@NoArgsConstructor        // Lombok：生成无参构造方法
@TableName("borrow_info") // 映射数据库表 borrow_info
public class BorrowInfo { // 借阅记录实体类

    @TableId(type = IdType.AUTO) // 标记主键为自动增长
    private Integer id;          // 借阅记录ID（主键，自增）

    private String name;         // 借阅人姓名

    private String bookName;     // 借阅的书名

    private LocalDateTime borrowTime;  // 借阅时间（对应数据库 DATETIME 字段）
}