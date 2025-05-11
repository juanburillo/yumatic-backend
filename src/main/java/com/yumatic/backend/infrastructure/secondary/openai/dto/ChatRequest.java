package com.yumatic.backend.infrastructure.secondary.openai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object (DTO) for representing a request to the OpenAI API.
 * This class encapsulates the model, messages, number of responses,
 * and the temperature for the chat request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRequest {

    private String model; // The model to use for the request (e.g., "gpt-4o-mini").

    private List<Message> messages; // A list of messages for the chat context.

    private int n; // The number of responses to generate.

    private double temperature; // Controls the randomness of the output (higher values mean more random).

    public ChatRequest(String model, String prompt) {
        this.model = model;
        this.messages = List.of(Message.builder().role("user").content(prompt).build()); // Create a message with the role "user".
        this.n = 1; // Default number of responses.
        this.temperature = 0.5; // Default temperature value for output randomness.
    }

}
