# Spring AI 2.0 + JDK 25 + OpenAI/Gemini/Ollama 선택 실행 가이드

## 1. 변경 요약

이 프로젝트는 다음 조합으로 수정되었습니다.

- JDK 25
- Spring Boot 4.0.3
- Spring AI 2.0.0
- OpenAI ChatModel
- Google GenAI / Gemini ChatModel
- Ollama ChatModel

기존에는 `ChatClient.Builder` 하나를 직접 주입받아 사용했습니다.  
수정 후에는 `AiChatService`가 등록된 `ChatModel`들을 수집하고, 요청 파라미터 `provider` 값에 따라 사용할 모델을 선택합니다.

지원 provider 값:

```text
openai
 gemini
 ollama
```

## 2. 환경변수

Windows PowerShell 예시:

```powershell
$env:OPENAI_API_KEY="본인의_OpenAI_API_Key"
$env:GEMINI_API_KEY="본인의_Gemini_API_Key"
$env:OPENAI_CHAT_MODEL="gpt-4o-mini"
$env:GEMINI_CHAT_MODEL="gemini-2.5-flash"
$env:OLLAMA_BASE_URL="http://localhost:11434"
$env:OLLAMA_CHAT_MODEL="gemma4"
```

IntelliJ에서는 다음 위치에서 등록합니다.

```text
Run/Debug Configurations
→ Environment variables
```

## 3. Ollama 준비

Ollama 서버를 실행합니다.

```bash
ollama serve
```

다른 터미널에서 모델을 내려받습니다.

```bash
ollama pull gemma4
```

특정 태그를 쓰고 싶다면 다음처럼 바꿀 수 있습니다.

```bash
ollama pull gemma4:e4b
```

그리고 환경변수도 맞춥니다.

```powershell
$env:OLLAMA_CHAT_MODEL="gemma4:e4b"
```

## 4. 호출 예시

사용 가능한 provider 확인:

```text
GET http://localhost:8080/chat/providers
```

OpenAI 호출:

```text
GET http://localhost:8080/chat?provider=openai&q=JWT를 쉽게 설명해줘
```

Gemini 호출:

```text
GET http://localhost:8080/chat?provider=gemini&q=JWT를 쉽게 설명해줘
```

Ollama 호출:

```text
GET http://localhost:8080/chat?provider=ollama&q=JWT를 쉽게 설명해줘
```

템플릿 호출:

```text
GET http://localhost:8080/chat/hello?provider=gemini&name=홍길동
```

더미 데이터 생성:

```text
GET http://localhost:8080/dummy?provider=ollama
```

SQL 생성:

```text
GET http://localhost:8080/sql?provider=openai&q=전체 사용자 목록을 보여줘
```

날짜 Tool 호출:

```text
GET http://localhost:8080/date/ko?provider=gemini
```

## 5. 주의 사항

`application.yaml`에는 API Key가 환경변수로 연결되어 있습니다.

```yaml
spring.ai.openai.api-key: ${OPENAI_API_KEY:dummy-openai-key}
spring.ai.google.genai.api-key: ${GEMINI_API_KEY:dummy-gemini-key}
```

기본값 `dummy-*`는 학생 PC에서 API Key가 없어도 애플리케이션이 시작되도록 둔 값입니다. 실제 OpenAI/Gemini 호출을 하려면 반드시 환경변수를 등록해야 합니다.

Ollama는 API Key가 필요 없지만, 로컬에서 Ollama 서버가 실행 중이어야 합니다.
