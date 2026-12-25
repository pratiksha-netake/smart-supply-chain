package com.smartsupply.config;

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
    public OpenAPI smartSupplyOpenApi() {
        final String schemeName = "bearerAuth";
        return new OpenAPI()
            .info(new Info()
                .title("SmartSupply AI — Enterprise Supply Chain & Inventory API")
                .version("2.0.0")
                .description("RESTful API for RBAC Authentication, Multi-Warehouse Inventory, Sales & CSV Ingestion, Python AI/ML Demand Forecasting, Smart Reorder Alerts, Purchase Orders (GRN), and Executive Analytics.")
                .contact(new Contact().name("SmartSupply AI Team — ZCOER Pune")))
            .addSecurityItem(new SecurityRequirement().addList(schemeName))
            .components(new Components().addSecuritySchemes(schemeName,
                new SecurityScheme()
                    .name(schemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}
