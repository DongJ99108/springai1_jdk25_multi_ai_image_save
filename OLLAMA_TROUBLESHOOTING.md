# Ollama 요청이 오래 걸릴 때 확인 사항

## 1. Ollama 서버 확인

```bash
ollama list
ollama ps
```

서버가 실행 중인지 확인합니다.

```bash
curl http://localhost:11434/api/tags
```

## 2. 모델 직접 실행 확인

```bash
ollama run gemma4:e2b "JWT를 5문장으로 쉽게 설명해줘"
```

`gemma4:latest`는 약 9.6GB 모델이므로 CPU 환경에서는 첫 응답이 1분 이상 걸릴 수 있습니다. 강의 실습은 `gemma4:e2b` 또는 더 작은 모델을 권장합니다.

## 3. Spring Boot 호출

일반 호출은 전체 답변이 끝날 때까지 브라우저가 대기합니다.

```text
http://localhost:8080/chat?provider=ollama&q=JWT를 쉽게 설명해줘
```

느릴 때는 스트리밍 API를 사용합니다.

```text
http://localhost:8080/chat/stream?provider=ollama&q=JWT를 쉽게 설명해줘
```

## 4. 환경변수 예시

Windows PowerShell:

```powershell
$env:OLLAMA_BASE_URL="http://localhost:11434"
$env:OLLAMA_CHAT_MODEL="gemma4:e2b"
$env:OLLAMA_NUM_PREDICT="256"
$env:OLLAMA_NUM_CTX="2048"
$env:OLLAMA_THINK="false"
```
