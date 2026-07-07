package com.example.springai1.controller;

import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImageOptions;
import org.springframework.ai.image.ImageOptionsBuilder;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

@Controller
public class ImageController {

    private static final String UPLOAD_DIR = "uploads";
    private static final DateTimeFormatter FILE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final ObjectProvider<ImageModel> imageModelProvider;

    public ImageController(ObjectProvider<ImageModel> imageModelProvider) {
        this.imageModelProvider = imageModelProvider;
    }

    // 이미지 생성은 현재 예제에서 OpenAI ImageModel을 사용합니다.
    // gpt-image-1은 결과 URL이 아니라 Base64 이미지 데이터가 반환될 수 있습니다.
    // 그래서 Base64를 PNG 파일로 저장한 뒤 /uploads/파일명 URL로 이동시킵니다.
    @GetMapping("/imgGen")
    public String generateImage(@RequestParam String request) {
        ImageModel imageModel = imageModelProvider.getIfAvailable();
        if (imageModel == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "사용 가능한 ImageModel이 없습니다. OpenAI 설정을 확인하세요."
            );
        }

        ImageOptions options = ImageOptionsBuilder.builder()
                .model("gpt-image-1")
                .width(1024)
                .height(1024)
                .build();

        ImagePrompt prompt = new ImagePrompt(request, options);
        ImageResponse response = imageModel.call(prompt);

        String b64Json = response.getResult()
                .getOutput()
                .getB64Json();

        if (b64Json == null || b64Json.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "이미지 Base64 결과가 없습니다. gpt-image-1 응답을 확인하세요."
            );
        }

        try {
            byte[] imageBytes = Base64.getDecoder().decode(b64Json);

            Path uploadDir = Paths.get(UPLOAD_DIR)
                    .toAbsolutePath()
                    .normalize();
            Files.createDirectories(uploadDir);

            String fileName = createImageFileName();
            Path imagePath = uploadDir.resolve(fileName);

            Files.write(
                    imagePath,
                    imageBytes,
                    StandardOpenOption.CREATE_NEW
            );

            System.out.println("생성 이미지 저장 위치 = " + imagePath);

            return "redirect:/uploads/" + fileName;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "이미지 Base64 디코딩에 실패했습니다.",
                    e
            );
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "생성 이미지를 파일로 저장하지 못했습니다.",
                    e
            );
        }
    }

    private String createImageFileName() {
        String time = LocalDateTime.now().format(FILE_TIME_FORMATTER);
        String random = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8);

        return "generated-" + time + "-" + random + ".png";
    }
}
