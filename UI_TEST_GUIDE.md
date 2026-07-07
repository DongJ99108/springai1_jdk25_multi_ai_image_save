# Spring AI Multi Provider UI 테스트 가이드

## 실행 주소

Spring Boot 실행 후 브라우저에서 아래 주소로 접속합니다.

```text
http://localhost:8080/
```

## 테스트 가능한 기능

메인 UI에서 다음 기능을 확인할 수 있습니다.

1. `/chat/providers` - 현재 등록된 AI provider 확인
2. `/chat` - 일반 채팅 요청
3. `/chat/stream` - 스트리밍 채팅 요청
4. `/chat/hello` - PromptTemplate 테스트
5. `/date/ko` - Tool Calling 테스트
6. `/dummy` - JSON entity 응답 테스트
7. `/sql` - 자연어 질문을 SQL로 변환하고 H2 DB 조회
8. `/news` - 뉴스 Tool 화면 이동
9. `/vision` - 이미지 분석 화면 이동
10. `/imgGen` - 이미지 생성 요청

## 권장 테스트 순서

1. 먼저 `Provider 목록 불러오기` 버튼으로 openai, gemini, ollama가 보이는지 확인합니다.
2. OpenAI 또는 Gemini로 일반 요청을 먼저 테스트합니다.
3. Ollama는 일반 요청보다 스트리밍 요청으로 먼저 테스트합니다.
4. Ollama 응답이 느리면 터미널에서 먼저 아래 명령을 확인합니다.

```bash
ollama list
ollama run gemma4:e2b "JWT를 5문장으로 쉽게 설명해줘"
```

## 환경변수 예시

Windows PowerShell 기준입니다.

```powershell
$env:OPENAI_API_KEY="본인의_OpenAI_API_Key"
$env:GEMINI_API_KEY="본인의_Gemini_API_Key"
$env:OLLAMA_BASE_URL="http://localhost:11434"
$env:OLLAMA_CHAT_MODEL="gemma4:e2b"
```

Ollama가 느린 PC에서는 다음처럼 더 작은 모델로 바꿔 테스트할 수 있습니다.

```powershell
ollama pull gemma3:1b
$env:OLLAMA_CHAT_MODEL="gemma3:1b"
```

환경변수를 바꾼 뒤에는 Spring Boot 애플리케이션을 다시 실행해야 합니다.
