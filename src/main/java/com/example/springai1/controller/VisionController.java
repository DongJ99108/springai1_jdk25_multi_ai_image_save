package com.example.springai1.controller;

import com.example.springai1.service.AiChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.MimeType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

//이미지 파일을 업로드하면 선택한 AI provider가 이미지를 분석해서 결과를 반환하는 Vision 컨트롤러
// GET  /vision
//  → 이미지 업로드 화면 출력
//
//POST /vision/upload
//  → 이미지 파일 + 질문 메시지 + provider를 받아서
//  → OpenAI / Gemini / Ollama 중 선택한 AI에게 이미지 분석 요청
//  → 분석 결과를 JSON으로 반환
@Controller
@RequestMapping("/vision")
public class VisionController {

    private final AiChatService aiChatService;

    public VisionController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @GetMapping
    public String visionPage() {
        return "vision";
    }

     //이미지 업로드 API
    // file: board.png
     //message: 이 이미지에 있는 내용을 설명해줘
     //provider: gemini
    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<Map<String, String>> vision(@RequestParam("file") MultipartFile file,
                                                      @RequestParam("message") String message,
                                                      @RequestParam(name = "provider", defaultValue = "openai") String provider) {
        Map<String, String> response = new HashMap<>();
        try {
            // 기본 메시지 처리
            String userMessage = (message == null || message.isEmpty()) ? "이미지 분석해줘" : message;

            // AI에게 이미지와 텍스트를 함께 전달
            String result = aiChatService.client(provider)
                    .prompt()
                    .user(userSpec -> userSpec
                            .text(userMessage)
                            .media(MimeType.valueOf(Objects.requireNonNull(file.getContentType())), file.getResource()))
                    .call()
                    .content();

            response.put("provider", provider);
            response.put("result", result);
            return ResponseEntity.ok(response);
        } catch (MaxUploadSizeExceededException e) {
            response.put("error", "업로드한 파일이 너무 큽니다. 최대 10MB 파일만 업로드 가능합니다.");
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(response);
        } catch (Exception e) {
            response.put("error", "파일 업로드 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
