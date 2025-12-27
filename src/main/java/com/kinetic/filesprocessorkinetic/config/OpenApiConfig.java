package com.kinetic.filesprocessorkinetic.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        .title("Files Processor Kinetic API")
                        .version("1.0.0")
                        .description("Asynchronous multi-threaded file processing system with parallel workers. " +
                                     "Supports text file analysis including word frequency, content summarization, " +
                                     "and comprehensive statistics tracking.")
                        .contact(new Contact()
                                .name("Kinetic Team")
                                .email("contact@kinetic.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local development server"),
                        new Server()
                                .url("https://api.kinetic.com")
                                .description("Production server")
                ));
    }
}
