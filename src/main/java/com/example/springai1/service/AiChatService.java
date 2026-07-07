package com.example.springai1.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AiChatService {
    // openai = openAiChatModel -> org.springframework.ai.openai.OpenAiChatModel
    //gemini = googleGenAiChatModel -> org.springframework.ai.google.genai.GoogleGenAiChatModel
    //ollama = ollamaChatModel -> org.springframework.ai.ollama.OllamaChatModel

    private final Map<String, ChatClient> chatClients;
    private final Map<String, String> modelInfo;

    // LinkedHashMap을 사용했기 때문에 입력 순서가 유지
    public AiChatService(Map<String, ChatModel> chatModels) {
        Map<String, ChatClient> clients = new LinkedHashMap<>();
        Map<String, String> info = new LinkedHashMap<>();

        // 등록된 ChatModel을 하나씩 꺼내서, 이 모델이 OpenAI인지 Gemini인지 Ollama인지 판별
        chatModels.forEach((beanName, chatModel) -> {
            String provider = detectProvider(beanName, chatModel);

            if (provider != null && !clients.containsKey(provider)) {
                clients.put(provider, ChatClient.builder(chatModel).build());
                info.put(provider, beanName + " -> " + chatModel.getClass().getName());
            }
        });

        // Map을 수정 불가능한 형태로 저장
        this.chatClients = Collections.unmodifiableMap(clients);
        this.modelInfo = Collections.unmodifiableMap(info);
    }

    // 사용자가 입력한 provider 값을 정리한 뒤, 해당 provider의 ChatClient를 찾습니다.
    // /chat?provider=gemini&q=JWT 설명해줘 -> gemini
    public ChatClient client(String provider) {
        String key = normalizeProvider(provider);
        ChatClient chatClient = chatClients.get(key);

        // 지원하지 않는 provider 처리
        if (chatClient == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "지원하지 않는 AI provider입니다. provider=openai, gemini, ollama 중 하나를 사용하세요. 현재 사용 가능: "
                            + chatClients.keySet()
            );
        }

        return chatClient;
    }

    // 일반 질문 메서드 : 일반 동기 요청
    // provider 선택
    //  ↓
    //ChatClient 찾기
    //  ↓
    //prompt 생성
    //  ↓
    //user 메시지 입력
    //  ↓
    //AI 호출
    //  ↓
    //응답 전체를 String으로 반환
    public String ask(String provider, String message) {
        return client(provider)
                .prompt()
                .user(shortAnswerPrompt(message))
                .call() // 답변이 완성될 때까지 기다립니다.  Ollama는 로컬 PC에서 모델을 직접 실행하기 때문에 “멈춘 것처럼” 오래 걸릴 수 있습니다.
                .content();
    }

    // 스트리밍 질문 메서드
    // 질문 전송
    //  ↓
    //AI가 첫 문장 생성
    //  ↓
    //바로 브라우저로 전달
    //  ↓
    //다음 문장 생성
    //  ↓
    //계속 전달
    // Flux<String> : 스트리밍 데이터가 여러 조각으로 계속 흘러오기 때문
       // String = 결과 하나
       // Flux<String> = 시간이 지나면서 여러 String 조각이 계속 도착
    // Ollama 테스트에서는 일반 요청보다 이 스트리밍 요청을 먼저 사용하는 것이 좋습니다.
    public Flux<String> stream(String provider, String message) {
        return client(provider)
                .prompt()
                .user(shortAnswerPrompt(message))
                .stream()  // <- .call() 대신
                .content();
    }

    // 프롬프트 가공 메서드
    private String shortAnswerPrompt(String message) {
        return "답변은 한국어로, 초보자가 이해하기 쉽게 5~8문장 이내로 설명하세요. 질문: " + message;
    }

    // 사용 가능한 provider 확인
    public Set<String> availableProviders() {
        return chatClients.keySet();
    }

    // 모델 정보 확인
    public Map<String, String> modelInfo() {
        return modelInfo;
    }

    // provider 이름 정규화
    private String normalizeProvider(String provider) {
        // provider가 비어 있는 경우 기본값으로 OpenAI를 사용
        if (provider == null || provider.isBlank()) {
            if (chatClients.containsKey("openai")) {
                return "openai";
            }
            return chatClients.keySet().stream()
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "등록된 ChatModel이 없습니다. build.gradle 의존성과 application.yaml 설정을 확인하세요."
                    )); // 아무 ChatModel도 없으면 HTTP 503(SERVICE_UNAVAILABLE) 오류를 발생
        }

        // provider 이름 변환
        String value = provider.toLowerCase(Locale.ROOT).replace("_", "-");

        // provider=gpt      → openai
        // provider=chatgpt  → openai
        return switch (value) {
            case "openai", "open-ai", "gpt", "chatgpt" -> "openai";
            case "gemini", "google", "google-genai", "genai" -> "gemini";
            case "ollama", "local", "gemma", "gemma4" -> "ollama";
            default -> value;
        };
    }

    // provider 자동 판별
    private String detectProvider(String beanName, ChatModel chatModel) {
        String text = (beanName + " " + chatModel.getClass().getName()).toLowerCase(Locale.ROOT);

        if (text.contains("openai") || text.contains("open-ai")) {
            return "openai";
        }
        if (text.contains("google") || text.contains("genai") || text.contains("gemini")) {
            return "gemini";
        }
        if (text.contains("ollama")) {
            return "ollama";
        }
        return null;
    }
}

//전체 실행 흐름
//
//브라우저에서 다음 요청을 보냈다고 가정하겠습니다.
//
//http://localhost:8080/chat?provider=gemini&q=JWT를 쉽게 설명해줘
//
//전체 흐름은 다음과 같습니다.
//
//브라우저 요청
//  ↓
//ChatController
//  ↓
//AiChatService.ask("gemini", "JWT를 쉽게 설명해줘")
//  ↓
//normalizeProvider("gemini")
//  ↓
//"gemini"
//  ↓
//chatClients.get("gemini")
//  ↓
//Gemini용 ChatClient 선택
//  ↓
//shortAnswerPrompt()
//  ↓
//한국어 5~8문장 제한 프롬프트 생성
//  ↓
//ChatClient.prompt().user(...).call().content()
//  ↓
//Gemini API 호출
//  ↓
//응답 문자열 반환
//  ↓
//브라우저 출력
//
//Ollama 스트리밍 요청은 다음 흐름입니다.
//
//브라우저 요청
//  ↓
/// chat/stream?provider=ollama&q=JWT 설명
//  ↓
//AiChatService.stream("ollama", ...)
//  ↓
//Ollama용 ChatClient 선택
//  ↓
//.stream().content()
//  ↓
//Flux<String>으로 조금씩 응답
//  ↓
//브라우저에 순차 출력