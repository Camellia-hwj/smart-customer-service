package com.demo.ai.aiassistant.utils;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class DocumentParser {

    private final Tika tika;

    public DocumentParser() {
        this.tika = new Tika();
    }

    /**
     * 解析上传的文件，自动检测格式并提取纯文本
     * @param file Spring 的 MultipartFile 对象
     * @return 文件的纯文本内容
     * @throws IOException 文件读取失败时抛出
     * @throws TikaException 文档解析异常时抛出
     */
    // [reference:4]
    public String parseToString(MultipartFile file) throws IOException, TikaException {
        return tika.parseToString(file.getInputStream());
    }
}