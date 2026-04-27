package com.demo.ai.aiassistant.rag;

import com.demo.ai.aiassistant.client.DeepSeekClient;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final KnowledgeBaseService knowledgeBaseService;
    private final DeepSeekClient deepSeekClient;

    public RagService(KnowledgeBaseService knowledgeBaseService, DeepSeekClient deepSeekClient) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.deepSeekClient = deepSeekClient;
    }

    /**
     * 基于知识库的问答
     */
    public String askWithContext(String question) {
        // 1. 将问题用真实 Embedding 向量化
        List<List<Float>> questionEmbeddings = deepSeekClient.getEmbeddings(Collections.singletonList(question));
        if (questionEmbeddings.isEmpty()) {
            return "抱歉，向量化服务异常，请稍后重试。";
        }
        List<Float> questionVector = questionEmbeddings.get(0);

        // 2. 从知识库检索 Top3 文本块
        List<String> contexts = knowledgeBaseService.retrieve(questionVector, 3);

        // 3. 拼接 Prompt
        String contextStr = contexts.stream().collect(Collectors.joining("\n\n"));
        String prompt = "你是一个企业客服，请根据以下资料回答用户问题。如果资料里没有相关信息，请礼貌说明。\n\n"
                + "【资料】\n" + contextStr + "\n\n"
                + "【用户问题】" + question;

        // 4. 调用大模型生成最终答案
        return deepSeekClient.chat(prompt);
    }
}