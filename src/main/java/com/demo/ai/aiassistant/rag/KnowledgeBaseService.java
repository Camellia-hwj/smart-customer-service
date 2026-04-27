package com.demo.ai.aiassistant.rag;

import com.demo.ai.aiassistant.client.DeepSeekClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private final List<DocChunk> chunks = new ArrayList<>();
    private final DeepSeekClient deepSeekClient;

    public KnowledgeBaseService(DeepSeekClient deepSeekClient) {
        this.deepSeekClient = deepSeekClient;
    }

    /**
     * 添加文档（分块 + 向量化）
     */
    public void addDocument(String title, String content) {
        // 1. 分块
        List<String> texts = TextSplitter.split(content, 200);
        // 2. 调用真实 Embedding 生成向量
        List<List<Float>> vectors = deepSeekClient.getEmbeddings(texts);
        // 3. 存入内存库
        for (int i = 0; i < texts.size(); i++) {
            chunks.add(new DocChunk(texts.get(i), vectors.get(i)));
        }
    }

    /**
     * 根据问题向量检索 TopN 个最相关文本块
     */
    public List<String> retrieve(List<Float> questionVector, int topN) {
        return chunks.stream()
                .sorted(Comparator.comparingDouble(
                                (DocChunk c) -> VectorUtils.cosineSimilarity(questionVector, c.getVector()))
                        .reversed())
                .limit(topN)
                .map(DocChunk::getText)
                .collect(Collectors.toList());
    }

    public int getAllChunksCount() {
        return chunks.size();
    }
}