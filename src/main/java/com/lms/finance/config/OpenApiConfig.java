package com.lms.finance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI financeServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LMS Finance Service API")
                        .description("Handles course fee structures, student invoices, idempotent payments, refunds, and balance summaries.")
                        .version("1.0.0"));
    }
}
