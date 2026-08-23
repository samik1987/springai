package com.example.springai.advisors;

import com.example.springai.models.AiResponse;
import com.example.springai.service.ChatMemoryCleanupService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
public class CustomRemoveChatSafeGuardAdvisor implements CallAdvisor {

    private final List<String> sensitiveWords = List.of(
            "password",
            "secret",
            "credit card",
            "api key"
    );

    private static final String FAILURE_MESSAGE =
            "Sorry, I cannot process this request because it contains sensitive information.";

    private final ChatMemoryCleanupService cleanupService;

    private final ObjectMapper objectMapper;

    public CustomRemoveChatSafeGuardAdvisor(
            ChatMemoryCleanupService cleanupService,ObjectMapper objectMapper) {

        this.cleanupService = cleanupService;
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatClientResponse adviseCall(
            ChatClientRequest request,
            CallAdvisorChain chain) {

        String userPrompt = request.prompt()
                .getUserMessage()
                .getText();

        String conversationId =
                (String) request.context()
                        .get(ChatMemory.CONVERSATION_ID);

        boolean unsafe = sensitiveWords.stream()
                .anyMatch(word ->
                        userPrompt.toLowerCase()
                                .contains(word.toLowerCase())
                );

        if (unsafe) {

            // Remove the prompt if it was already stored
            cleanupService.removeUserPrompt(
                    conversationId,
                    userPrompt
            );

            return createFailureResponse();
        }

        return chain.nextCall(request);
    }

    private ChatClientResponse createFailureResponse() {



        AiResponse aiResponse = new AiResponse("Restricted",FAILURE_MESSAGE,"2026");


        String json;

        try {
            json = objectMapper.writeValueAsString(aiResponse);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

//        AssistantMessage assistantMessage =
//                new AssistantMessage(FAILURE_MESSAGE);

        AssistantMessage assistantMessage =
                new AssistantMessage(json);


        Generation generation =
                new Generation(assistantMessage);

        ChatResponse chatResponse =
                new ChatResponse(List.of(generation));

        return ChatClientResponse.builder()
                .chatResponse(chatResponse)
                .build();
    }

    @Override
    public String getName() {
        return "CustomRemoveChatSafeGuardAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
