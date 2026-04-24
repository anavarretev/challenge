package cl.tempo.challenge.shared.config;


import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.*;

import java.util.List;


@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tempo Challenge API")
                        .version("1.0.0")
                        .description("API REST en Spring Boot")
                        .contact(new Contact()
                                .name("Alexis Navarrete")
                                .email("alexisnavarretevillalobos@gmail.com")
                        )
                )
                .servers(List.of(
                        new Server().url("http://localhost:8080/api/v1").description("Local")
                ));
    }
}
