package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息通知数据访问层
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
