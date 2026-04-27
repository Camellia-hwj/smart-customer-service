package com.demo.ai.aiassistant.rag;

import java.util.ArrayList;
import java.util.List;

public class TextSplitter {
    public static List<String> split(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) return chunks;
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            chunks.add(text.substring(start, end));
            start = end;
        }
        return chunks;
    }
}