package com.yumatic.backend.infrastructure.primary.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Yumatic API")
                .version("1.0.0-alpha.2") // Update with project version change.
                .description("The Yumatic API powers Yumatic, a web application that uses AI to generate custom recipes based on user input.")
        );
    }

}
