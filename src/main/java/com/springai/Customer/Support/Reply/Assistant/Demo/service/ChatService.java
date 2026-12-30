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
import java.util.Optional;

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

    public ReplyOutput reply(Complaint complaint, String provider) {
//        SystemPromptTemplate systemPromptTemplate = SystemPromptTemplate.builder()
//                .resource(resource)
//                .build();
        Map<String, Object> variables = Map.of("tone", complaint.getTone(), "customerName", complaint.getCustomerName());
        PromptTemplate systemPromptTemplate = PromptTemplate.builder()
                .resource(resource)
                .variables(variables)
                .build();
        if("groq".equalsIgnoreCase(provider)){
            try {
                ChatResponse chatResponse = groqChatClient
                        .prompt()
                        .system(system -> system
                                .text(resource)
                                .param("customerName",
                                        complaint.getCustomerName())
                                .param("tone", complaint.getTone()))
                        .user(complaint.getComplaint())
                        .call()
                        .chatResponse();

                return ReplyOutput.builder()
                        .reply(chatResponse.getResult().getOutput().getText())
                        .model(chatResponse.getMetadata().getModel())
                        .inputTokens(chatResponse.getMetadata().getUsage().getPromptTokens())
                        .outputTokens(chatResponse.getMetadata().getUsage().getCompletionTokens())
                        .finishReason(chatResponse.getResult().getMetadata().getFinishReason())
                        .build();
            } catch (Exception e) {
                log.error("Error occurred while processing chat request", e);
//                throw new RuntimeException(e);
                try {
                    ChatResponse chatResponse = openAiChatClient
                            .prompt()
                            .system(system -> system
                                    .text(resource)
                                    .param("customerName",
                                            complaint.getCustomerName())
                                    .param("tone", complaint.getTone()))
                            .user(complaint.getComplaint())
                            .call()
                            .chatResponse();

                    return ReplyOutput.builder()
                            .reply(chatResponse.getResult().getOutput().getText())
                            .model(chatResponse.getMetadata().getModel())
                            .inputTokens(chatResponse.getMetadata().getUsage().getPromptTokens())
                            .outputTokens(chatResponse.getMetadata().getUsage().getCompletionTokens())
                            .finishReason(chatResponse.getResult().getMetadata().getFinishReason())
                            .build();
                } catch (Exception ex) {
                    log.error("Unable to call groq as well as openai chatmodels " + ex.getMessage());
                    throw new RuntimeException(ex);
                }

            }
        }
        try {
            ChatResponse chatResponse = openAiChatClient
                    .prompt()
                    .system(system -> system
                            .text(resource)
                            .param("customerName",
                                    complaint.getCustomerName())
                            .param("tone", complaint.getTone()))
                    .user(complaint.getComplaint())
                    .call()
                    .chatResponse();

            return ReplyOutput.builder()
                    .reply(chatResponse.getResult().getOutput().getText())
                    .model(chatResponse.getMetadata().getModel())
                    .inputTokens(chatResponse.getMetadata().getUsage().getPromptTokens())
                    .outputTokens(chatResponse.getMetadata().getUsage().getCompletionTokens())
                    .finishReason(chatResponse.getResult().getMetadata().getFinishReason())
                    .build();
        } catch (Exception e) {
            log.error("Exception occurred: {}", e);
            throw e;
        }
    }

    public Flux<ReplyOutput> streamReply(Complaint complaint, String provider) {
        Map<String, Object> variables = Map.of("tone", complaint.getTone(), "customerName", complaint.getCustomerName());
        PromptTemplate systemPromptTemplate = PromptTemplate.builder()
                .resource(resource)
                .variables(variables)
                .build();

        if(provider.equalsIgnoreCase("groq")) {
            return groqChatClient
                    .prompt()
                    .system(system -> system
                            .text(resource)
                            .param("customerName",
                                    complaint.getCustomerName())
                            .param("tone", complaint.getTone()))
                    .user(complaint.getComplaint())
                    .stream()
                    .chatResponse()
                    .map(chatResponse -> {

                        var result = chatResponse.getResult();
                        var metadata = chatResponse.getMetadata();
                        var usage = metadata.getUsage();

                        return ReplyOutput.builder()
                                .reply(result != null
                                        ? result.getOutput().getText()
                                        : "")
                                .model(metadata.getModel())
                                .inputTokens(usage != null
                                        ? usage.getPromptTokens()
                                        : 0)
                                .outputTokens(usage != null
                                        ? usage.getCompletionTokens()
                                        : 0)
                                .finishReason(result != null
                                        ? result.getMetadata().getFinishReason()
                                        : null).build();
                    }).doOnError(e -> log.error("Exception occurred: {}", e));
        }
        return openAiChatClient
                .prompt()
//                    .system("")
                .system(systemPromptTemplate.render())
                .user(complaint.toString())
                .stream()
                .chatResponse()
                .map(chatResponse -> {

                    var result = chatResponse.getResult();
                    var metadata = chatResponse.getMetadata();
                    var usage = metadata.getUsage();

                    return ReplyOutput.builder()
                            .reply(result != null
                                    ? result.getOutput().getText()
                                    : "")
                            .model(metadata.getModel())
                            .inputTokens(usage != null
                                    ? usage.getPromptTokens()
                                    : 0)
                            .outputTokens(usage != null
                                    ? usage.getCompletionTokens()
                                    : 0)
                            .finishReason(result != null
                                    ? result.getMetadata().getFinishReason()
                                    : null).build();
                }).doOnError(e -> log.error("Exception occurred: {}", e));
    }
}
