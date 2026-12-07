package gal.usc.etse.es.sigrate.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API de SigRate",
                version = "1.0.0",
                description = "API REST para valorar asignaturas y opinar sobre ellas. "
                        + "Solo se puede reseñar una asignatura de los grados en los que el usuario está matriculado.",
                contact = @Contact(name = "Equipo SigRate", email = "david.miranda@rai.usc.es")),
        servers = @Server(url = "http://localhost:8080", description = "Desarrollo local"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Pega aquí el accessToken que devuelve /auth/login")
public class OpenApiConfig {}