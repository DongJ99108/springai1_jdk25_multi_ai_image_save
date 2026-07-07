package com.example.springai1.controller;

import com.example.springai1.service.AiChatService;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final AiChatService aiChatService;

    public ChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    // 예: /chat?provider=openai&q=JWT를 설명해줘
    // 예: /chat?provider=gemini&q=JWT를 설명해줘
    // 예: /chat?provider=ollama&q=JWT를 설명해줘
    @GetMapping
    public String chat(@RequestParam(name = "q") String question,
                       @RequestParam(name = "provider", defaultValue = "openai") String provider) {
        return aiChatService.ask(provider, question);
    }

    // Ollama처럼 로컬 모델이 느릴 때는 이 스트리밍 API를 사용하면
    // 응답 전체가 끝날 때까지 기다리지 않고 토큰이 생성되는 대로 브라우저에 표시됩니다.
    // 예: /chat/stream?provider=ollama&q=JWT를 쉽게 설명해줘
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam(name = "q") String question,
                                   @RequestParam(name = "provider", defaultValue = "ollama") String provider) {
        return aiChatService.stream(provider, question);
    }

    @GetMapping("/hello")
    public String chatWithTemplate(@RequestParam(name = "name") String name,
                                   @RequestParam(name = "provider", defaultValue = "openai") String provider) {
        PromptTemplate promptTemplate = new PromptTemplate("안녕? 내 이름은 {name} 이야");
        Prompt prompt = promptTemplate.create(Map.of("name", name));

        return aiChatService.client(provider)
                .prompt(prompt)
                .call()
                .content();
    }

    @GetMapping("/providers")
    public Map<String, Object> providers() {
        return Map.of(
                "availableProviders", aiChatService.availableProviders(),
                "modelInfo", aiChatService.modelInfo()
        );
    }
}
