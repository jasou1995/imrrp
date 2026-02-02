package com.example.imrrp_back_end.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.imrrp_back_end.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}

