package com.springai.Customer.Support.Reply.Assistant.Demo.service;

import com.springai.Customer.Support.Reply.Assistant.Demo.dto.Complaint;
import com.springai.Customer.Support.Reply.Assistant.Demo.dto.ReplyOutput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;

@Service
@Slf4j
public class ChatService {

    private final ChatClient groqChatClient;

    private final ChatClient openAiChatClient;

    @Value("classpath:/prompts/support-system.st")
    private Resource resource;

    public ChatService(@Qualifier("groqChatClient") ChatClient chatClient,
                       @Qualifier("openAiChatModel") ChatModel chatModel) {
        this.groqChatClient = chatClient;
        this.openAiChatClient = ChatClient.builder(chatModel).build();
    }

    public ReplyOutput reply(Complaint complaint) {
//        SystemPromptTemplate systemPromptTemplate = SystemPromptTemplate.builder()
//                .resource(resource)
//                .build();
        Map<String, Object> variables = Map.of("tone", complaint.getTone(), "customerName", complaint.getCustomerName());
        PromptTemplate systemPromptTemplate = PromptTemplate.builder()
                .resource(resource)
                .variables(variables)
                .build();
        try {
            ChatResponse chatResponse = openAiChatClient
                    .prompt()
//                    .system("")
                    .system(systemPromptTemplate.getTemplate())
                    .user(complaint.toString())
                    .call()
                    .chatResponse();

            return ReplyOutput.builder()
                    .reply(chatResponse.getResult().getOutput().getText())
                    .model(chatResponse.getMetadata().getModel())
                    .inputToken(chatResponse.getMetadata().getUsage().getPromptTokens())
                    .outputToken(chatResponse.getMetadata().getUsage().getCompletionTokens())
                    .finishReason(chatResponse.getResult().getMetadata().getFinishReason())
                    .build();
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
