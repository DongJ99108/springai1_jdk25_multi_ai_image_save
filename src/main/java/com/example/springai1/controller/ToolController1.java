package com.example.springai1.controller;

import com.example.springai1.service.AiChatService;
import com.example.springai1.service.HackNewsTools;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

// 뉴스 검색 Tool Calling 화면을 처리하는 Spring MVC 컨트롤러
///news 화면을 보여주고,
//사용자가 뉴스 주제를 입력하면,
//OpenAI / Gemini / Ollama 중 선택한 provider를 통해
//HackNewsTools를 사용하여 Hacker News 기사를 검색하고
//AI가 한글로 정리해서 반환합니다.

// POST /news
    //  request=Spring AI 최신 뉴스 알려줘
    // provider=gemini
@Controller
@RequestMapping("news")
public class ToolController1 {

    private final AiChatService aiChatService;

    public ToolController1(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @GetMapping
    public String showNewsPage() {
        return "news";
    }

    @PostMapping
    @ResponseBody
    public String getNews(@RequestParam("request") String request,
                          @RequestParam(name = "provider", defaultValue = "openai") String provider) {
        return aiChatService.client(provider)
                .prompt()    // AI에게 보낼 프롬프트 작성을 시작
                .system("당신은 뉴스 전문가입니다. 사용자의 질문에서 주제를 영문으로 추출하여 최신 뉴스를 제공합니다. 최종 결과물은 한글로 작성합니다.")
                   // system 메시지는 AI의 역할과 답변 규칙을 정합니다.
                    // 너는 뉴스 전문가다.
                    // 사용자의 질문에서 검색 주제를 뽑아라.
                    // 검색 주제는 영문으로 추출해라.  -> HackNewsTools는 Hacker News Algolia API를 사용합니다. Hacker News는 영어 기반 글
                    // 최신 뉴스를 제공해라.
                    // 최종 답변은 한글로 작성해라.
                .tools(new HackNewsTools())
                    // HackNewsTools를 AI가 사용할 수 있는 도구로 등록합니다.
                    // 즉, AI가 필요하다고 판단하면 이 클래스 안의 @Tool 메서드를 호출할 수 있습니다
                .user(request)
                    // 사용자가 입력한 질문을 AI에게 전달 : Spring AI 관련 최신 뉴스 5개 알려줘
                .call() // .call()은 동기 호출입니다.
                .content();   // 최종 답변 문자열만 꺼냅니다.
                // 주위 :Ollama에서는 Tool Calling이 모델에 따라 잘 안 될 수 있음
    }
}
