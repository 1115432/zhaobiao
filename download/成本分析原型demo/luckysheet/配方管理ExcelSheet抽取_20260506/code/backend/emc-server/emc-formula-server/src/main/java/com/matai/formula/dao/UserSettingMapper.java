package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.UserSetting;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户自定义配置数据访问层
 *
 * @author Matai
 * @date 2025-08-13
 */
@Mapper
public interface UserSettingMapper extends BaseMapper<UserSetting> {

}