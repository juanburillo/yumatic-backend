package com.yumatic.backend.infrastructure.secondary.openai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    private String model;

    private List<Message> messages;

    private int n; // The number of responses to generate.

    private double temperature; // Controls the randomness of the output (higher values mean more random).

    @JsonProperty("response_format")
    private Map<String, String> responseFormat;

}
