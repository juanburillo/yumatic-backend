package com.yumatic.backend.infrastructure.secondary.openai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class for creating a customized {@link RestTemplate} instance
 * to interact with the OpenAI API. This class sets the necessary
 * authorization header using the OpenAI API key.
 */
@Configuration
public class OpenAIRestTemplate {

    @Value("${openai.api.key}")
    private String openaiApiKey;

    /**
     * Creates and configures a {@link RestTemplate} bean for making API requests to OpenAI.
     * This {@link RestTemplate} includes an interceptor that adds the Authorization header with the OpenAI API key.
     *
     * @return a {@link RestTemplate} configured with an Authorization header for OpenAI API requests.
     */
    @Bean
    public RestTemplate openaiRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().add("Authorization", "Bearer " + openaiApiKey);
            return execution.execute(request, body);
        });
        return restTemplate;
    }

}
