package com.demo.ai.aiassistant.controller;

import com.demo.ai.aiassistant.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DocumentService documentService;

    public AdminController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * 管理员上传文档，自动解析并加入知识库
     */
    @PostMapping("/documents/upload")
    public ResponseEntity<String> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            int chunksCount = documentService.processAndStore(file);
            return ResponseEntity.ok(
                    "文档 '" + file.getOriginalFilename() + "' 处理完成，共添加 " + chunksCount + " 个知识块。");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("文档处理失败：" + e.getMessage());
        }
    }
}