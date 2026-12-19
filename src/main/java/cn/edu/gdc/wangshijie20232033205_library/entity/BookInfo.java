package cn.edu.gdc.wangshijie20232033205_library.entity;   // 包声明：放在 entity 实体包下

import com.baomidou.mybatisplus.annotation.IdType;         // 导入主键类型枚举
import com.baomidou.mybatisplus.annotation.TableId;        // 导入主键注解
import com.baomidou.mybatisplus.annotation.TableName;      // 导入表名注解
import lombok.AllArgsConstructor;                          // 导入全参构造注解（Lombok）
import lombok.Data;                                        // 导入 getter/setter 注解（Lombok）
import lombok.NoArgsConstructor;                           // 导入无参构造注解（Lombok）

@Data                     // Lombok：自动生成 getter、setter、toString 等方法
@AllArgsConstructor       // Lombok：生成全参数构造方法
@NoArgsConstructor        // Lombok：生成无参构造方法
@TableName("book_info")   // 映射数据库表 book_info
public class BookInfo {   // 图书库存实体类

    @TableId(type = IdType.AUTO)  // 标记主键，AUTO = 数据库自增
    private Integer id;           // 图书ID（主键，自增）

    private String bookName;      // 书名

    private Integer stock;        // 剩余可借数量

    private Integer total;        // 总数量
}