package com.ai.chat.mapper;

import com.ai.chat.entity.AiChat;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 对话数据访问接口
 * 
 * 继承MyBatis-Plus BaseMapper，提供对话表的基础CRUD操作。
 * 自定义方法通过XML或@Select注解实现。
 */
public interface ChatMapper extends BaseMapper<AiChat> {
}
