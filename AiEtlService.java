package com.example.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AiEtlService {

    private final ChatClient chatClient;

    public AiEtlService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public record ExtractedEntity(String name, String type, String relationship) {}
    public record EtlResult(List<ExtractedEntity> entities) {}

    public EtlResult extractEntitiesFromText(String rawText) {
        String promptTemplate = """
                Phân tích đoạn văn bản sau và trích xuất tất cả các thực thể chính (người, tổ chức, địa điểm)
                cùng với loại của chúng và mối quan hệ giữa chúng:
                
                VĂN BẢN:
                {text}
                """;

        return chatClient.prompt()
                .user(u -> u.text(promptTemplate).param("text", rawText))
                .call()
                .entity(EtlResult.class);
    }
}