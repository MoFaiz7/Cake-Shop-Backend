package com.cakeshop.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Cake Shop API", version = "1.0.0", description = "REST API for Cake Shop e-commerce platform. "
                +
                "Features include cake catalog, cart, orders, reviews, and user authentication.", contact = @Contact(name = "Cake Shop Support", email = "support@cakeshop.com"), license = @License(name = "MIT License", url = "https://opensource.org/licenses/MIT")), servers = {
                                @Server(url = "http://localhost:8060", description = "Local Development Server")
                })
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, bearerFormat = "JWT", scheme = "bearer")
public class OpenApiConfig {
}
