package com.springai.Customer.Support.Reply.Assistant.Demo.service;

import com.springai.Customer.Support.Reply.Assistant.Demo.dto.Complaint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@Slf4j
public class ChatService {

    private final ChatClient groqChatClient;

    private final ChatClient openAiChatClient;

    public ChatService(@Qualifier("groqChatClient") ChatClient chatClient,
                       @Qualifier("openAiChatModel") ChatModel chatModel) {
        this.groqChatClient = chatClient;
        this.openAiChatClient = ChatClient.builder(chatModel).build();
    }

    public String reply(Complaint complaint) {
//        SystemPromptTemplate systemPromptTemplate = SystemPromptTemplate.builder()
//                .resource(resource)
//                .build();
        try {
            return openAiChatClient
                    .prompt()
                    .system("You are a Customer Support Reply Agent. User will give you a complaint and you will generate a reply to the complaint in the tone specified by the user. The reply should be concise and to the point.")
                    .user(complaint.toString())
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Exception occurred: {}", e);
            throw e;
        }
    }

    public Flux<String> stream(String query) {
        //UserMessage userMessage = new UserMessage(query);
        //SystemMessage systemMessage = new SystemMessage("You are a senior java developer");
        /*SystemPromptTemplate systemPromptTemplate = SystemPromptTemplate.builder()
                .resource(resource)
                .build();*/
        //Prompt systemPrompt = new Prompt(new SystemMessage(resource));
        //Prompt systemPrompt = systemPromptTemplate.create(Map.of("user", "Dhruv"));
        return openAiChatClient
                .prompt()
                .user(query)
                .stream()
                .content();
    }
}
