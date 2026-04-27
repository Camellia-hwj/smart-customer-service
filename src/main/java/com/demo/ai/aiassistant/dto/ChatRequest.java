package com.demo.ai.aiassistant.dto;

import lombok.Data;
import java.util.List;

@Data
public class ChatRequest {
    private String question;          // 用户最新问题
    private List<Message> history;    // 历史对话
    private boolean useRag = false;   // 是否使用知识库增强
}