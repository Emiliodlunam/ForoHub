package com.forohub;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "ForoHub API",
        version = "1.0",
        description = "API REST de foro — Oracle ONE Challenge. Gestión de tópicos y respuestas con autenticación JWT.",
        contact = @Contact(name = "Emilio de Luna", email = "emiliodlunam@gmail.com")
    )
)
public class ForohubApplication {
    public static void main(String[] args) {
        SpringApplication.run(ForohubApplication.class, args);
    }
}
