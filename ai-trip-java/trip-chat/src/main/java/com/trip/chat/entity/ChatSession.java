package com.trip.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会话实体类
 * 对应数据库chat_session表
 */
@Data
@TableName("chat_session")
public class ChatSession {
    /** 会话ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 用户ID（可选，未登录时为空） */
    private Long userId;
    /** 会话唯一标识 */
    private String sessionId;
    /** 消息历史（JSON格式） */
    private String messages;
    /** 状态 0=活跃 1=已结束 */
    private Integer status;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}