package com.fingenius.backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fingenius.backend.service.ChatService;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> payload) {

        Map<String, String> response = new HashMap<>();

        String message = payload.get("message");
        String email = payload.get("email");  // email from frontend

        if (email == null || email.isEmpty()) {
            email = "akankshashivarkar215@gmail.com"; // fallback
        }

        String reply = chatService.getReply(message, email);

        response.put("reply", reply);

        return response;
    }
}