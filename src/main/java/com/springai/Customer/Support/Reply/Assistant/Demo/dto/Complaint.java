package com.springai.Customer.Support.Reply.Assistant.Demo.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class Complaint {

    private String customerName;

    private String complaint;

    private String tone;
}
