package com.ecom.webbanhang.controller;

import com.ecom.webbanhang.dto.chat.ChatRequest;
import com.ecom.webbanhang.dto.chat.ChatResponse;
import com.ecom.webbanhang.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @PostMapping("/messages")
    public ResponseEntity<ChatResponse> message(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatService.reply(request.getMessage()));
    }
}
