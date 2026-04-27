package com.demo.ai.aiassistant.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DeepSeekClient {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate;
    private final WebClient webClient;

    public DeepSeekClient(RestTemplate restTemplate,
                          @Value("${deepseek.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * 普通同步单轮调用
     */
    public String chat(String userPrompt) {
        return chatWithMessages(Collections.singletonList(
                Map.of("role", "user", "content", userPrompt)));
    }

    /**
     * 多轮对话调用（含降级处理）
     */
    public String chatWithMessages(List<Map<String, String>> messages) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> body = Map.of(
                    "model", "qwen-plus",
                    "messages", messages,
                    "temperature", 0.7
            );

            org.springframework.http.HttpEntity<Map<String, Object>> entity =
                    new org.springframework.http.HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    baseUrl + "/v1/chat/completions",
                    entity,
                    Map.class
            );

            Map<String, Object> respBody = response.getBody();
            List<Map<String, Object>> choices = (List<Map<String, Object>>) respBody.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");

        } catch (Exception e) {
            log.error("调用大模型失败: {}", e.getMessage());
            // 降级兜底话术
            return "很抱歉，当前系统繁忙，请稍后再试。如需紧急帮助，请联系人工客服。";
        }
    }

    /**
     * 流式调用（SSE）
     */
    public Flux<String> chatStream(String userPrompt) {
        Map<String, Object> body = Map.of(
                "model", "qwen-plus",
                "messages", Collections.singletonList(
                        Map.of("role", "user", "content", userPrompt)),
                "stream", true
        );

        return webClient.post()
                .uri("/v1/chat/completions")
                .headers(h -> h.setBearerAuth(apiKey))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToFlux(String.class)
                .filter(line -> line.startsWith("data: "))
                .map(line -> line.substring(6))
                .filter(data -> !"[DONE]".equals(data.trim()))
                .map(this::extractContent);
    }

    private String extractContent(String jsonLine) {
        try {
            JsonNode node = new ObjectMapper().readTree(jsonLine);
            JsonNode choices = node.get("choices");
            if (choices != null && choices.size() > 0) {
                JsonNode delta = choices.get(0).get("delta");
                if (delta != null && delta.has("content")) {
                    return delta.get("content").asText();
                }
            }
        } catch (Exception e) {
            log.error("解析流消息失败: {}", e.getMessage());
        }
        return "";
    }

    // ========== Embedding 向量化调用 ==========

    /**
     * 调用百炼 Embedding API，为多段文本生成向量
     * @param texts 需要向量化的文本列表
     * @return 每个文本对应的向量列表（顺序一致）
     */
    public List<List<Float>> getEmbeddings(List<String> texts) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", "text-embedding-v4");
        body.put("input", texts);
        body.put("dimensions", 1024);

        try {
            Map<String, Object> response = webClient.post()
                    .uri("/v1/embeddings")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            List<Map<String, Object>> dataList = (List<Map<String, Object>>) response.get("data");
            List<List<Float>> embeddings = new ArrayList<>();
            for (Map<String, Object> item : dataList) {
                List<Double> embeddingDoubles = (List<Double>) item.get("embedding");
                List<Float> embeddingFloats = embeddingDoubles.stream()
                        .map(Double::floatValue)
                        .collect(Collectors.toList());
                embeddings.add(embeddingFloats);
            }
            return embeddings;
        } catch (Exception e) {
            log.error("获取向量失败: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
}