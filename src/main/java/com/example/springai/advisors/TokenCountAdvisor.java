package com.example.springai.advisors;

import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class TokenCountAdvisor  implements CallAdvisor {
    //Logger logger = (Logger) LoggerFactory.getLogger(TokenCountAdvisor.class);

    @Override
    public String getName() {
        return this.getClass().getName();
    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {

            ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

            System.out.println("Total token consumed ="+ chatClientResponse.chatResponse().getMetadata().getUsage().getTotalTokens());

            //logger.info("Total token consumed ="+ chatClientResponse.chatResponse().getMetadata().getUsage().getTotalTokens());

        return chatClientResponse;
    }
}
