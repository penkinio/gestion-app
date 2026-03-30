package com.gestion.service.controller;


import com.gestion.service.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    // ----------------------------------------------------------------
    // POST /api/chat — Chat simple
    // ----------------------------------------------------------------
    @PostMapping
    public ResponseEntity<Map<String, Object>> chat(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Le champ 'message' est requis"));
        }

        String sid = sessionId != null ? sessionId : chatService.createSession();
        log.info("POST /api/chat sessionId={}", sid);

        String response = chatService.chat(sid, message);

        return ResponseEntity.ok(Map.of(
                "sessionId", sid,
                "response", response
        ));
    }

    // ----------------------------------------------------------------
    // POST /api/chat/stream — Chat streaming (SSE)
    // ----------------------------------------------------------------
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        String message = body.get("message");
        String sid = sessionId != null ? sessionId : chatService.createSession();
        log.info("POST /api/chat/stream sessionId={}", sid);

        return chatService.chatStream(sid, message);
    }

    // ----------------------------------------------------------------
    // POST /api/chat/domain/{domain} — Chat avec domaine ciblé
    // ----------------------------------------------------------------
    @PostMapping("/domain/{domain}")
    public ResponseEntity<Map<String, Object>> chatWithDomain(
            @PathVariable String domain,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Le champ 'message' est requis"));
        }

        String sid = sessionId != null ? sessionId : chatService.createSession();
        log.info("POST /api/chat/domain/{} sessionId={}", domain, sid);

        String response = chatService.chatWithDomain(sid, message, domain);

        return ResponseEntity.ok(Map.of(
                "sessionId", sid,
                "domain", domain,
                "response", response
        ));
    }

    // ----------------------------------------------------------------
    // GET /api/chat/session — Créer une session
    // ----------------------------------------------------------------
    @GetMapping("/session")
    public ResponseEntity<Map<String, String>> createSession() {
        String sessionId = chatService.createSession();
        return ResponseEntity.ok(Map.of("sessionId", sessionId));
    }

    // ----------------------------------------------------------------
    // GET /api/chat/health — Health check
    // ----------------------------------------------------------------
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "mcp-client",
                "llm", "ollama/deepseek-r1:14b",
                "mcp", "http://localhost:8090"
        ));
    }
}