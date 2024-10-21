package com.recipy.backend.infrastructure.secondary.openai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRequest {

    private String model;

    private List<Message> messages;

    private int n;

    private double temperature;

    public ChatRequest(String model, String prompt) {
        this.model = model;
        this.messages = List.of(Message.builder().role("user").content(prompt).build());
        this.n = 1;
        this.temperature = 0.5;
    }

}
