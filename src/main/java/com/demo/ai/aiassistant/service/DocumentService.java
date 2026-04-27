package com.demo.ai.aiassistant.service;

import com.demo.ai.aiassistant.rag.KnowledgeBaseService;
import com.demo.ai.aiassistant.utils.DocumentParser;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Service
public class DocumentService {

    private final DocumentParser documentParser;
    private final KnowledgeBaseService knowledgeBaseService;

    public DocumentService(DocumentParser documentParser, KnowledgeBaseService knowledgeBaseService) {
        this.documentParser = documentParser;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    /**
     * 处理上传文件：解析 -> 分块 -> 向量化 -> 存入知识库
     * @return 新增的文档块数量
     */
    public int processAndStore(MultipartFile file) throws IOException, TikaException {
        int beforeCount = knowledgeBaseService.getAllChunksCount();

        // 1. 提取纯文本
        String content = documentParser.parseToString(file);

        // 2. 调用 KnowledgeBaseService 进行分块、向量化、入库
        knowledgeBaseService.addDocument(file.getOriginalFilename(), content);

        int afterCount = knowledgeBaseService.getAllChunksCount();
        return afterCount - beforeCount;
    }
}