// mapper/BookInfoMapper.java   // 文件说明：图书库存表对应的 Mapper 接口
package cn.edu.gdc.wangshijie20232033205_library.mapper;   // 包声明：放在 mapper 持久层包下

import cn.edu.gdc.wangshijie20232033205_library.entity.BookInfo;  // 导入图书实体
import com.baomidou.mybatisplus.core.mapper.BaseMapper;           // 导入 MyBatis-Plus 基础 Mapper
import org.apache.ibatis.annotations.Mapper;                      // 导入 Mapper 注解

@Mapper                                      // 标记为 MyBatis 的 Mapper（让 Spring 扫描到）
public interface BookInfoMapper extends BaseMapper<BookInfo> {   // 继承泛型基础 Mapper，获得增删改查方法
}