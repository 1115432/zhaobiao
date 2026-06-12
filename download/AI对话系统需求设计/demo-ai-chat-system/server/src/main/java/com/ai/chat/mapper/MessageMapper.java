package com.ai.chat.mapper;

import com.ai.chat.entity.AiMessage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 消息数据访问接口
 * 
 * 继承MyBatis-Plus BaseMapper，提供消息表的基础CRUD操作。
 * 包含按对话ID查询历史消息的自定义方法。
 */
public interface MessageMapper extends BaseMapper<AiMessage> {

    /**
     * 按对话ID查询全部历史消息（按创建时间正序）
     * 用于加载LLM对话上下文
     * @param chatId 对话ID
     * @return 消息列表（按时间正序）
     */
    @Select("SELECT * FROM ai_message WHERE chat_id = #{chatId} ORDER BY create_time ASC")
    List<AiMessage> selectByChatId(String chatId);

    /**
     * 查询对话的第一条用户消息内容
     * 用于自动生成对话标题
     * @param chatId 对话ID
     * @return 第一条用户消息，不存在则返回null
     */
    @Select("SELECT * FROM ai_message WHERE chat_id = #{chatId} AND role = 'user' ORDER BY create_time ASC LIMIT 1")
    AiMessage selectFirstUserMsg(String chatId);
}
