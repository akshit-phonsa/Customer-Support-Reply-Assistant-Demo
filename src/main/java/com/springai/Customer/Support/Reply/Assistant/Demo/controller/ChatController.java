package com.springai.Customer.Support.Reply.Assistant.Demo.controller;

import com.springai.Customer.Support.Reply.Assistant.Demo.dto.Complaint;
import com.springai.Customer.Support.Reply.Assistant.Demo.dto.ReplyOutput;
import com.springai.Customer.Support.Reply.Assistant.Demo.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/chat")
    private ResponseEntity<ReplyOutput> reply(@RequestBody Complaint complaint){
        return ResponseEntity.ok(chatService.reply(complaint));
    }
}
