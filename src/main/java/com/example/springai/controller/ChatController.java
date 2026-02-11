package com.example.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class ChatController {


    private final OpenAiChatModel _openAiChatModel;
    private final OllamaChatModel _ollamaChatModel;

    @Autowired
    private ChatClient _chatClient;

    private ChatController(OpenAiChatModel openAiChatModel ,OllamaChatModel ollamaChatModel )
    {

        _openAiChatModel = openAiChatModel;
        _ollamaChatModel = ollamaChatModel;
    }
    @PostMapping("/openai/chat")
    public String getOpenAIResponse(@RequestBody String message)
    {
        return _openAiChatModel.call(message);
    }

    @PostMapping("/ollama/chat")
    public String getOllamaResponse(@RequestBody String message)
    {
        //return _ollamaChatModel.call(message);
        return _chatClient.prompt()
                .system("Give short and precise technical answers.")
                .user(message)
                .call()
                .content();
    }
}
