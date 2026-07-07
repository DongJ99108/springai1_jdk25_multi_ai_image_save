package com.example.springai1.controller;

import com.example.springai1.dto.User;
import com.example.springai1.service.AiChatService;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("dummy")
public class DummyController {

    private final AiChatService aiChatService;

    public DummyController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @GetMapping
    public List<User> dummy(@RequestParam(name = "provider", defaultValue = "openai") String provider) {
        return aiChatService.client(provider)
                .prompt()
                .user("더미 데이터를 10개 생성해줘. JSON 배열 형식으로만 응답해줘.")
                .call()
                .entity(new ParameterizedTypeReference<>() {});
    }
}
