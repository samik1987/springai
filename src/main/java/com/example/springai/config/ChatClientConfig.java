package com.example.springai.config;

import com.example.springai.advisors.TokenCountAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChatClientConfig {

    @Bean(name = "OllamaChatClient")
    public ChatClient ollamaClient(OllamaChatModel model) {
        return ChatClient.builder(model).build();
    }

    @Bean(name= "OpenAiChatClient")
    public ChatClient openAiClient(OpenAiChatModel model , ChatMemory chatMemory) {

        MessageChatMemoryAdvisor messageChatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();

        return ChatClient
                .builder(model)
                .defaultOptions(
                        OpenAiChatOptions.builder()
                                .maxTokens(500)
                                .temperature(0.3)
                                .build()
                )
                .defaultAdvisors(
                messageChatMemoryAdvisor,
                new TokenCountAdvisor(),
                new SimpleLoggerAdvisor(),
                new SafeGuardAdvisor(List.of("sex" ,"porn"))
                )
                .build();
    }
}
