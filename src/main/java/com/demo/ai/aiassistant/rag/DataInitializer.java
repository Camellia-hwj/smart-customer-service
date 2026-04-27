package com.demo.ai.aiassistant.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {
    private final KnowledgeBaseService knowledgeBaseService;

    public DataInitializer(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @PostConstruct
    public void init() {
        knowledgeBaseService.addDocument("退货政策",
                "我们支持7天无理由退货，退货商品需保持原包装完整。退款将在收到退货后3个工作日内退回原支付方式。");
        knowledgeBaseService.addDocument("客服联系方式",
                "您可以拨打客服热线 400-123-4567，或发送邮件至 support@example.com。在线客服工作时间：周一至周五 9:00-18:00。");
        knowledgeBaseService.addDocument("产品保修",
                "所有电子产品享受1年质保，自购买之日起计算。非人为损坏免费维修，请保留购买凭证。");
    }
}