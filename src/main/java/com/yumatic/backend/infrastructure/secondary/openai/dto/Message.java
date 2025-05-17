package com.yumatic.backend.infrastructure.secondary.openai.dto;

import lombok.*;

/**
 * Data Transfer Object (DTO) for representing a message in the OpenAI API request/response.
 * This class encapsulates the role of the message sender and the content of the message.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {

    private String role; // The role of the sender, e.g., "user" or "assistant".

    private String content; // The content of the message being sent or received.

}
