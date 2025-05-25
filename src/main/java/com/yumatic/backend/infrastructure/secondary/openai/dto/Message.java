package com.yumatic.backend.infrastructure.secondary.openai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a message in the OpenAI API request/response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    private String role; // The role of the sender, e.g., "user" or "assistant".

    private String content; // The content of the message being sent or received.

}
