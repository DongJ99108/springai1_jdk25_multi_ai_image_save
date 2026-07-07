package com.example.springai1.controller;

import com.example.springai1.service.AiChatService;
import com.example.springai1.service.DateTimeTools;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Spring AI Tool Calling을 이용해서 “내일 날짜”를 AI가 답변하도록 만드는 예제 컨트롤러
//  사용자 요청
//  ↓
//ToolController2
//  ↓
//선택한 AI provider의 ChatClient 사용
//  ↓
//DateTimeTools를 Tool로 등록
//  ↓
//AI가 날짜 계산이 필요하다고 판단하면 DateTimeTools 호출
//  ↓
//최종 답변 반환
@RestController
@RequestMapping("/date")
public class ToolController2 {

    private final AiChatService aiChatService;

    public ToolController2(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    // ollama 는 tools() 지원을 잘 하지 않는다

    @GetMapping("/ko")
    public String tool1(@RequestParam(name = "provider", defaultValue = "openai") String provider) {
        return aiChatService.client(provider)
                .prompt("""
                        현재 날짜가 필요한 질문입니다.
                        반드시 제공된 DateTimeTools 도구를 호출해서 현재 날짜를 확인한 뒤,
                        한국어로 내일이 몇 월 몇 일인지 답하세요.

                        질문: 내일은 몇 일일까?
                    """)
                .tools(new DateTimeTools())
                .call()
                .content();
    }

    @GetMapping("/en")
    public String tool2(@RequestParam(name = "provider", defaultValue = "openai") String provider) {
        String today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")).toString();
        return aiChatService.client(provider)
                .prompt("""                                
                   Today's date is %s.
                   Please answer in Korean what month and day tomorrow is.
                   """.formatted(today))
                //.tools(new DateTimeTools())
                .call()
                .content();
    }
}
