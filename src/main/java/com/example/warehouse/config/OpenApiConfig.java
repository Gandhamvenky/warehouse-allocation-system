package com.example.warehouse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI warehouseOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Warehouse Allocation System API")
                        .version("1.0.0")
                        .description("APIs for warehouse CRUD, inventory allocation, stock transfer, and allocation history audit.")
                        .contact(new Contact().name("Enterprise Warehouse Team").email("support@example.com"))
                        .license(new License().name("Internal Use")));
    }
}
