package com.demo.ai.aiassistant.controller;

import com.demo.ai.aiassistant.rag.KnowledgeBaseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeController(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @PostMapping("/add")
    public String addDocument(@RequestParam String title, @RequestBody String content) {
        knowledgeBaseService.addDocument(title, content);
        return "知识已添加，当前文档块数量：" + knowledgeBaseService.getAllChunksCount();
    }
}