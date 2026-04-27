package com.demo.ai.aiassistant.rag;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DocChunk {
    private String text;
    private List<Float> vector;   // 向量
}