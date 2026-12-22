package isep.psoft.aisafe.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI aisafeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AISafe - Maintenance Service API")
                        .description("Maintenance microservice of the distributed AISafe "
                                + "system (SIDIS 2026/27): templates and records (WP#4). CQRS: commands (POST/PATCH) "
                                + "run on the replica that owns the record and publish events to RabbitMQ; every GET is "
                                + "answered from this replica's read models, which hold the data of every replica "
                                + "(eventually consistent). Assignment 3 (/api/v3): step T3a of the SFO saga "
                                + "(maintenance window of an aircraft; the saga itself uses RabbitMQ), the idempotency "
                                + "log of saga commands and the dead-letter procedure. Authorize with a JWT — "
                                + "in development obtain one with POST /auth/dev-token, e.g. "
                                + "{\"username\":\"tech1\",\"roles\":[\"MAINTENANCE_TECHNICIAN\"]}, "
                                + "MAINTENANCE_SUPERVISOR, ATCC, MAINTENANCE_ENGINEER, FLIGHT_PLANNER, AUDITOR or ADMIN.")
                        .version("v5"))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
