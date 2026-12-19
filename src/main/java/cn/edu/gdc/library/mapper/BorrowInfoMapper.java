package cn.edu.gdc.wangshijie20232033205_library.mapper;   // 包声明：放在 mapper 持久层包下

import cn.edu.gdc.wangshijie20232033205_library.entity.BorrowInfo;  // 导入借阅记录实体
import com.baomidou.mybatisplus.core.mapper.BaseMapper;             // 导入 MyBatis-Plus 基础 Mapper
import org.apache.ibatis.annotations.Mapper;                        // 导入 Mapper 注解

/**
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
@Mapper                                     // 标记为 MyBatis 的 Mapper（让 Spring 扫描到）
public interface BorrowInfoMapper extends BaseMapper<BorrowInfo> {  // 继承泛型基础 Mapper，获得增删改查方法
}
