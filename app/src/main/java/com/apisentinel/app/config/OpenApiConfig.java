package com.apisentinel.app.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiSentinelOpenApi() {
        final String schemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("API Sentinel — Employee & Department REST API")
                        .version("1.0.0")
                        .description("""
                                Target Spring Boot 3 REST API for the API Sentinel QA Automation Framework.
                                Authenticate via `POST /api/auth/login` and click **Authorize** to paste your Bearer JWT.
                                A companion genuine SOAP service (WSDL + XSD validation) is available at `/ws/employees.wsdl`.
                                """)
                        .contact(new Contact().name("API Sentinel QA").url("https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
