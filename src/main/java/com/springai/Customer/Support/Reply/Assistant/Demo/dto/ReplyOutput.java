package com.springai.Customer.Support.Reply.Assistant.Demo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReplyOutput {

    private String reply;

    private String model;

    private Integer inputTokens;

    private Integer outputTokens;

    private String finishReason;
}
