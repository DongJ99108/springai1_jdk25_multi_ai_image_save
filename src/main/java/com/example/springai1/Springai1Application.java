package com.example.springai1;

import com.example.springai1.service.AiChatService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Springai1Application {

    // Spring Boot 애플리케이션이 시작된 직후, 현재 사용할 수 있는 AI provider 목록과 등록된 ChatModel 정보를 콘솔에 출력하는 코드
    public static void main(String[] args) {
        SpringApplication.run(Springai1Application.class, args);
    }

    @Bean
    public CommandLineRunner runner(AiChatService aiChatService) {
        return args -> {
            System.out.println("사용 가능한 AI provider: " + aiChatService.availableProviders());
            System.out.println("등록된 ChatModel 정보: " + aiChatService.modelInfo());
        };
    }
}

//실행 흐름

//1. main() 실행
//2. Spring Boot 시작
//3. @SpringBootApplication이 컴포넌트 스캔
//4. AiChatService가 Service Bean으로 등록
//5. OpenAI/Gemini/Ollama ChatModel Bean 등록
//6. CommandLineRunner Bean 실행
//7. 사용 가능한 provider 목록 출력
//8. 브라우저에서 / 로 접속해 UI 테스트
//
//그림처럼 표현하면 다음과 같습니다.
//
//[Springai1Application]
//        ↓
//[SpringApplication.run()]
//        ↓
//[Spring Container 생성]
//        ↓
//[AiChatService Bean 등록]
//        ↓
//[ChatModel Bean 등록]
//   ├─ OpenAiChatModel
//   ├─ GoogleGenAiChatModel
//   └─ OllamaChatModel
//        ↓
//[CommandLineRunner 실행]
//        ↓
//콘솔 출력:
//사용 가능한 AI provider: [...]
//등록된 ChatModel 정보: [...]
