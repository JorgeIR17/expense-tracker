package dev.expensetracker.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/** Configuración de la documentación OpenAPI (Swagger UI). */
@Configuration
public class OpenApiConfig {

    private static final String SCHEME = "bearerAuth";

    /**
     * Define los metadatos de la API y el esquema de seguridad Bearer JWT,
     * que habilita el botón Authorize de Swagger UI.
     *
     * @return la descripción OpenAPI de la aplicación
     */
    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Expense Tracker API")
                        .version("1.0.0")
                        .description("API REST para el control de gastos personales"))
                .components(new Components().addSecuritySchemes(SCHEME,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME));
    }
}
