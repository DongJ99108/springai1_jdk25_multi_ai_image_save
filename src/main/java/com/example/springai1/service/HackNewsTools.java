package com.example.springai1.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
// 전 세계의 개발자, 창업가, 기술 애호가들이 모여 컴퓨터 과학, 스타트업, 그리고 다양한 지적 주제에 대해 토론을 나누는 커뮤니티
// Spring AI Tool Calling 예제용 도구 클래스
// AI 모델이 최신 Hacker News 기사가 필요하다고 판단하면,
//HackNewsTools.apply() 메서드를 호출해서 외부 API에서 기사 목록을 가져오게 하는 도구입니다.
//Spring AI에서 Tool Calling은 AI 모델이 애플리케이션 안의 메서드나 외부 API 연결 기능을 필요할 때 호출할 수 있게 해주는 기능입니다.
// Spring AI 문서에서도 @Tool 애노테이션을 사용해 메서드를 도구로 등록할 수 있다고 설명합니다.
// https://docs.spring.io/spring-ai/reference/api/tools.html?utm_source=chatgpt.com

public class HackNewsTools {
    // RestTemplate은 Java 코드에서 외부 HTTP API를 호출할 때 사용하는 Spring의 HTTP 클라이언트입니다.
    // 이 코드에서는 아래 Hacker News 검색 API를 호출합니다.
    // https://hn.algolia.com/api/v1/search?query={query}&tags=story
    // 즉, 사용자가 "spring ai"라고 검색하면 실제로는 다음과 비슷한 요청을 보냅니다.
    // https://hn.algolia.com/api/v1/search?query=spring ai&tags=story
    private final RestTemplate restTemplate = new RestTemplate();

    // Tool이 붙어 있기 때문에 Spring AI가 이 메서드를 AI가 호출할 수 있는 도구로 인식
    // AI 모델이 최신 뉴스가 필요하다고 판단
    //  ↓
    //HackNewsTools.apply() 호출
    //  ↓
    //Request에서 query 추출
    //  ↓
    //Hacker News API 호출
    //  ↓
    //기사 제목과 URL 목록 생성
    //  ↓
    //Response(summary) 반환
    //  ↓
    //AI가 그 결과를 바탕으로 최종 답변 작성
    // 중요한 점은 AI 모델이 직접 인터넷을 검색하는 것이 아니라, Java 코드가 외부 API를 호출하고 그 결과를 AI에게 전달한다는 것입니다

    //  request {query : 검색어  limit : 가져올 기사 개수(없음:현재 제한없음)}
    //  response는 Tool 실행 결과 :  { "summary": "다음은 요청하신 주제에 대한 최신 뉴스입니다:\n- ..." }
        // 이 결과를 AI 모델이 다시 읽고 사용자에게 자연어로 답변합니다.
    @Tool
    public Response apply(Request request) {
        String query = request.query();

        List<String> articles = fetchNewsArticles(query);
        String summary = summarizeArticles(articles);

        return new Response(summary);
    }

    // Hacker News 기사 가져오기
    private List<String> fetchNewsArticles(String query) {
        System.out.println("Fetching news articles for query: " + query);
        String url = "https://hn.algolia.com/api/v1/search?query={query}&tags=story";
        Map<String, Object> response = restTemplate.getForObject(url, Map.class, query);

        List<String> articles = new ArrayList<>();

        List<Map<String, Object>> hits = (List<Map<String, Object>>) response.get("hits");

        // 기사 제목과 URL 추출
        if (hits != null) {
            for (Map<String, Object> hit : hits) {
                String title = (String) hit.get("title");
                String articleUrl = (String) hit.get("url");
                articles.add(title + "\n" + (articleUrl != null ? articleUrl : ""));
            }
        }

        return articles;
    }

     //기사 목록 요약 문자열 만들기
    private String summarizeArticles(List<String> articles) {
        if (articles.isEmpty()) {
            return "해당 주제에 대한 기사를 찾을 수 없습니다.";
        }

        StringBuilder content = new StringBuilder("다음은 요청하신 주제에 대한 최신 뉴스입니다:\n");
        for (String article : articles) {
            content.append("- ").append(article).append("\n");
        }
        return content.toString();
    }

    public record Request(String query, Integer limit) {}
    public record Response(String summary) {}
}

//전체 실행 흐름

// Hacker News에서 Spring AI 관련 최신 글을 찾아줘 요청하면
//
//Controller에서는 대략 다음처럼 호출할 수 있습니다.
//String answer = aiChatService.client(provider)
//        .prompt()
//        .user("Hacker News에서 Spring AI 관련 최신 글을 찾아줘")
//        .tools(new HackNewsTools())
//        .call()
//        .content();


//전체 흐름은 다음과 같습니다.
//
//사용자 질문
//  ↓
//ChatController 또는 ToolController
//  ↓
//ChatClient.prompt()
//  ↓
//.tools(new HackNewsTools()) 등록
//  ↓
//AI 모델이 도구 호출 필요 판단
//  ↓
//HackNewsTools.apply(Request request) 실행
//  ↓
//fetchNewsArticles(query)
//  ↓
//Hacker News API 호출
//  ↓
//summarizeArticles(articles)
//  ↓
//Response(summary) 반환
//  ↓
//AI 모델이 최종 답변 생성
//  ↓
//브라우저 출력