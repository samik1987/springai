package com.example.springai.service;

import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMemoryCleanupService {

    private final ChatMemoryRepository chatMemoryRepository;

    public ChatMemoryCleanupService(ChatMemoryRepository chatMemoryRepository) {
        this.chatMemoryRepository = chatMemoryRepository;
    }

    public void removeUserPrompt(
            String conversationId,
            String promptToRemove) {

        List<Message> messages =
                chatMemoryRepository.findByConversationId(conversationId);

        List<Message> filteredMessages =
                messages.stream()
                        .filter(message -> {

                            if (message instanceof UserMessage userMessage) {
                                return !userMessage.getText()
                                        .equals(promptToRemove);
                            }

                            return true;
                        })
                        .toList();

        chatMemoryRepository.saveAll(
                conversationId,
                filteredMessages
        );
    }
}