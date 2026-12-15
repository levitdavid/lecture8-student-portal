package lecture.eight.student.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Описание REST API для Swagger UI и схема входа по JWT (кнопка Authorize)
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Student Portal API",
        version = "1.0",
        description = "REST API для студентов и пользователей. Сначала получите токен в POST /api/auth/login, "
                + "потом нажмите Authorize и вставьте его."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
