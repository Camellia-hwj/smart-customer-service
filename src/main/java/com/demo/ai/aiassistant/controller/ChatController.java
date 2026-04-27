package com.demo.ai.aiassistant.controller;

import com.demo.ai.aiassistant.client.DeepSeekClient;
import com.demo.ai.aiassistant.dto.ChatRequest;
import com.demo.ai.aiassistant.dto.Message;
import com.demo.ai.aiassistant.rag.RagService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final DeepSeekClient deepSeekClient;
    private final RagService ragService;

    public ChatController(DeepSeekClient deepSeekClient, RagService ragService) {
        this.deepSeekClient = deepSeekClient;
        this.ragService = ragService;
    }

    /**
     * 对话接口（支持多轮 + RAG）
     */
    @PostMapping("/ask")
    public ResponseEntity<String> ask(@RequestBody ChatRequest request) {
        if (request.isUseRag()) {
            // RAG 模式（忽略历史，可自行扩展）
            String answer = ragService.askWithContext(request.getQuestion());
            return ResponseEntity.ok(answer);
        } else {
            // 多轮对话模式
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", "你是一个专业、友好的企业客服助手。"));
            if (request.getHistory() != null) {
                for (Message msg : request.getHistory()) {
                    messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
                }
            }
            messages.add(Map.of("role", "user", "content", request.getQuestion()));
            String answer = deepSeekClient.chatWithMessages(messages);
            return ResponseEntity.ok(answer);
        }
    }

    /**
     * 流式接口
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question) {
        return deepSeekClient.chatStream(question);
    }
}