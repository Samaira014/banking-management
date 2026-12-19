package com.banking.bankingmanagement.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class SwaggerConfig {

	@Bean
    public OpenAPI bankingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Banking Management System API")
                        .description("Enterprise-grade backend API documentation featuring JWT security, ACID transactions, stored procedures, and global exception handling.")
                        .version("v1.0.0"))
                // Configure Global JWT Authorization Header support in Swagger UI
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth",
                                new SecurityScheme()
                                        .name("BearerAuth")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT access token here (e.g. eyJhbGciOi...)")));
    }

    @Bean
    CommandLineRunner openSwaggerUI(Environment environment) {
        return args -> {
            String port = environment.getProperty("server.port", "8080");
            String swaggerUrl = "http://localhost:" + port + "/swagger-ui/index.html";
            
            try {
                String os = System.getProperty("os.name").toLowerCase();
                Runtime rt = Runtime.getRuntime();
                
                if (os.contains("win")) {
                    rt.exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", swaggerUrl});
                } else if (os.contains("mac")) {
                	rt.exec(new String[]{"open", swaggerUrl});
                } else if (os.contains("nix") || os.contains("nux")) {
                    rt.exec(new String[]{"xdg-open", swaggerUrl});
                }
                System.out.println("Swagger UI opened automatically in your default browser: " + swaggerUrl);
            } catch (Exception e) {
                System.out.println("Could not open browser automatically. Please open: " + swaggerUrl);
            }
        };
    }
}