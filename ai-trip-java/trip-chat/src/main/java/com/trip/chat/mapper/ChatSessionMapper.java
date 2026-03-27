package com.trip.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.trip.chat.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会话Mapper接口
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
}