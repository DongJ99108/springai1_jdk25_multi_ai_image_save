package com.example.springai1.controller;

import com.example.springai1.dto.SqlResponse;
import com.example.springai1.service.AiChatService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

// 사용자가 자연어로 질문하면 AI가 SQL을 생성하고, 생성된 SQL을 H2 DB에 실행한 뒤 결과를 반환하는 컨트롤러
@RestController
@RequestMapping("sql")
public class SqlController {
    @Value("classpath:/schema.sql")
    private Resource ddlResource;

    @Value("classpath:/sql-prompt-template.st")
    private Resource sqlPromptTemplateResource;

    private final AiChatService aiChatService;
    private final JdbcTemplate jdbcTemplate;

    public SqlController(AiChatService aiChatService,
                         JdbcTemplate jdbcTemplate) {
        this.aiChatService = aiChatService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public SqlResponse sql(@RequestParam(name = "q") String question,
                           @RequestParam(name = "provider", defaultValue = "openai") String provider) throws IOException {
        String schema = ddlResource.getContentAsString(Charset.defaultCharset());

        String query = aiChatService.client(provider)
                .prompt()
                .user(userSpec -> userSpec
                        .text(sqlPromptTemplateResource)
                        .param("question", question)
                        .param("ddl", schema)
                )
                .call()
                .content();

        if (query != null && query.toLowerCase().startsWith("select")) {
            return new SqlResponse(query, jdbcTemplate.queryForList(query));
        }

        return new SqlResponse(query, List.of());
    }
}

//전체 실행 흐름
//
//브라우저에서 다음 요청을 보냈다고 가정하겠습니다.
//
//http://localhost:8080/sql?provider=gemini&q=전체 책 목록을 보여줘
//
//실행 흐름은 다음과 같습니다.
//
//브라우저 요청
//  ↓
//SqlController.sql()
//  ↓
//q 파라미터 추출
//  ↓
//provider 파라미터 추출
//  ↓
//schema.sql 읽기
//  ↓
//sql-prompt-template.st 읽기
//  ↓
//AiChatService에서 Gemini ChatClient 선택
//  ↓
//AI에게 질문 + DDL 전달
//  ↓
//AI가 SELECT SQL 생성
//  ↓
//SELECT 문인지 검사
//  ↓
//JdbcTemplate으로 SQL 실행
//  ↓
//SqlResponse 반환
//  ↓
//브라우저에 JSON 출력
//
//그림처럼 보면 다음 구조입니다.
//
//[사용자]
//   ↓ 자연어 질문
//[SqlController]
//   ↓ schema.sql + prompt template
//[AiChatService]
//   ↓ provider 선택
//[OpenAI / Gemini / Ollama]
//   ↓ SQL 생성
//[JdbcTemplate]
//   ↓ SQL 실행
//[H2 DB]
//   ↓ 결과
//[SqlResponse]