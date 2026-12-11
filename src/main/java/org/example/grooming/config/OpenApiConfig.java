package org.example.grooming.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Dog Grooming API",
        description = "REST API сайта по грумингу собак",
        version = "1.0.0"))
public class OpenApiConfig {
}
