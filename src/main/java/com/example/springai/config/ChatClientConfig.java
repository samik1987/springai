package com.example.springai.config;

import com.example.springai.advisors.CustomRemoveChatSafeGuardAdvisor;
import com.example.springai.advisors.TokenCountAdvisor;
import com.example.springai.service.ChatMemoryCleanupService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChatClientConfig {

    @Autowired
    private JdbcChatMemoryRepository _jdbcChatMemoryRepository;

    @Autowired
    private  CustomRemoveChatSafeGuardAdvisor _safeGuardAdvisor;

    @Bean(name = "OllamaChatClient")
    public ChatClient ollamaClient(OllamaChatModel model) {
        return ChatClient.builder(model).build();
    }

//    @Bean
//    public ChatMemoryCleanupService getCleanupservice()
//    {
//        return new ChatMemoryCleanupService();
//    }

    @Bean(name= "OpenAiChatClient")
    public ChatClient openAiClient(OpenAiChatModel model , ChatMemory chatMemory) {

        chatMemory =  MessageWindowChatMemory.builder()
                .chatMemoryRepository(_jdbcChatMemoryRepository)
                .maxMessages(10)
                .build();

        MessageChatMemoryAdvisor messageChatMemoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory).build();

        return ChatClient
                .builder(model)
                .defaultOptions(
                        OpenAiChatOptions.builder()
                                .maxCompletionTokens(500)
                                .temperature(0.3)
                                .build()
                )
                .defaultAdvisors(
                        _safeGuardAdvisor,
                messageChatMemoryAdvisor,
                //new TokenCountAdvisor(),
                new SimpleLoggerAdvisor()
                //new SafeGuardAdvisor(List.of("sex" ,"porn"))
                )
                .build();
    }
}
