package com.sky.ai.controller;

import com.sky.ai.model.ChatMessage;
import com.sky.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/admin/ai")
@Slf4j
@RequiredArgsConstructor
public class AgentChatController {

    private final ChatClient chatClient;

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody List<ChatMessage> messages) {
        StringBuilder prompt = new StringBuilder();
        for (ChatMessage msg : messages) {
            prompt.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
        }
        log.info("AI stream chat: {}", messages.get(messages.size() - 1).getContent());
        return chatClient.prompt(prompt.toString())
                .stream()
                .content()
                .map(chunk -> chunk.replaceAll("(?m)^data:\\s*", ""));
    }

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody List<ChatMessage> messages) {
        StringBuilder prompt = new StringBuilder();
        for (ChatMessage msg : messages) {
            prompt.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
        }
        log.info("AI chat: {}", messages.get(messages.size() - 1).getContent());
        String reply = chatClient.prompt(prompt.toString())
                .call()
                .content();
        return Result.success(reply);
    }
}
