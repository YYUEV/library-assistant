package cn.edu.gdc.wangshijie20232033205_library.service;   // 包声明：放在 service 业务层包下

import cn.edu.gdc.wangshijie20232033205_library.entity.BookInfo;  // 导入图书实体
import com.baomidou.mybatisplus.extension.service.IService;        // 导入 MyBatis-Plus 服务接口

/**
 * 图书库存服务接口
 * @author WangShiJie
 * @version 1.0.0
 * @date 2026/9/16
 */
public interface BookInfoService extends IService<BookInfo> {   // 继承泛型服务接口，提供标准业务能力
}