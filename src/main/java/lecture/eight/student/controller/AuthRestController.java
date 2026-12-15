package lecture.eight.student.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lecture.eight.student.dto.LoginRequest;
import lecture.eight.student.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST-контроллер для операций аутентификации, таких как вход в систему.
 * <p>
 * При успешной аутентификации возвращает JWT-токен, который используется
 * для последующей авторизации пользователя при обращении к защищённым ресурсам.
 * </p>
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Аутентификация", description = "Получение JWT-токена")
public class AuthRestController {

    private static final Logger log = LoggerFactory.getLogger(AuthRestController.class);

    /** Менеджер аутентификации Spring Security. */
    @Autowired
    private AuthenticationManager authManager;

    /** Утилита для генерации и проверки JWT-токенов. */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Аутентифицирует пользователя и возвращает JWT-токен.
     *
     * @param request объект {@link User}, содержащий учётные данные (email и пароль)
     * @return JWT-токен при успешной аутентификации
     */
    @Operation(summary = "Вход в систему", description = "Аутентифицирует пользователя и возвращает JWT-токен")
    @ApiResponse(responseCode = "200", description = "Аутентификация успешна")
    @ApiResponse(responseCode = "401", description = "Неверные учётные данные")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);
            log.info("Вход через API: {}", userDetails.getUsername());
            return ResponseEntity.ok(token);
        } catch (AuthenticationException ex) {
            log.warn("Неудачный вход через API: {}", request.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Неверный email или пароль"));
        }
    }
}
