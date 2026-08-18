package com.example.ai.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class StructuredBeanController {

    private final ChatModel chatModel;

    public StructuredBeanController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public record BookDetails(String title, String author, List<String> keyThemes, int yearPublished) {}

    @GetMapping("/ai/structured/bean")
    public BookDetails getBookDetails(@RequestParam(value = "bookName", defaultValue = "Dế Mèn Phiêu Lưu Ký") String bookName) {
        BeanOutputConverter<BookDetails> outputConverter = new BeanOutputConverter<>(BookDetails.class);
        String format = outputConverter.getFormat();
        
        PromptTemplate promptTemplate = new PromptTemplate(
            "Cung cấp thông tin chi tiết về cuốn sách {bookName}. {format}"
        );
        promptTemplate.add("bookName", bookName);
        promptTemplate.add("format", format);

        Prompt prompt = promptTemplate.create();
        String response = chatModel.call(prompt).getResult().getOutput().getContent();
        return outputConverter.convert(response);
    }
}