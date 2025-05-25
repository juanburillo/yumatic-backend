package com.yumatic.backend.infrastructure.secondary.openai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    private String model; // e.g., "gpt-4o-mini".

    private List<Message> messages; // A list of messages for the chat context.

    private int n; // The number of responses to generate.

    private double temperature; // Controls the randomness of the output (higher values mean more random).

    public ChatRequest(String model, String prompt) {
        this.model = model;
        this.messages = List.of(
                Message.builder()
                        .role("user")
                        .content(prompt)
                        .build()
        );
        this.n = 1;
        this.temperature = 0.5;
    }

}
