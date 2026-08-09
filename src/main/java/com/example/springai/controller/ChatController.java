package com.example.springai.controller;

import com.example.springai.models.AiResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class ChatController {


    private final OpenAiChatModel _openAiChatModel;
    private final OllamaChatModel _ollamaChatModel;



    @Autowired
    @Qualifier("OllamaChatClient")
    private ChatClient _ollamaChatClient;

    @Autowired
    @Qualifier("OpenAiChatClient")
    private ChatClient _openAiChatClient;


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
        return _ollamaChatClient.prompt()
                .system("Give short and precise technical answers.")
                .user(message)
                .call()
                .content();
    }

    @PostMapping("/openai/metadata")
    public String getOpenAIResponseMetadata(@RequestBody String message, @RequestHeader String userid)
    {
        //PromptTemplate template = PromptTemplate.builder().template("we are act like {role}").build();

        PromptTemplate template = new PromptTemplate(
                new ClassPathResource("prompts/user-template.st")
        );

        String renderTemplate = template.render(Map.of(
                "role","Software Engineer",
                "audience-role","School Students"
        ));

//        return _openAiChatClient.prompt()
//                .system(renderTemplate)
//            //.system(sys-> sys.text("we are act like {role}").param("role" ,"Software Engineer"))
//            .user(message)
//            .call()
//            .chatResponse()
//                .getMetadata().toString();

                return _openAiChatClient.prompt()
                        .advisors( advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID , userid))
                .system(renderTemplate)
                //.system(sys-> sys.text("we are act like {role}").param("role" ,"Software Engineer"))
                .user(message)
                .call()

                        .content();


    }

    @PostMapping("/openai/model")
    public AiResponse getOpenAIResponseModel(@RequestBody String message) {

        Prompt pmt = new Prompt(message) ;

        return _openAiChatClient.prompt(pmt)
//                .system("Give short and precise technical answers with all details.")
//                .user(message)
                .call()
                .entity(AiResponse.class);
    }
}
