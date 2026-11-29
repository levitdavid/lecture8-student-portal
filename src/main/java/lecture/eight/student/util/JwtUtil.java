package lecture.eight.student.util;

import io.jsonwebtoken.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Утилитный класс для работы с JWT-токенами (JSON Web Token).
 * <p>
 * Отвечает за создание, валидацию и извлечение информации из токенов.
 * Используется в механизме аутентификации и авторизации пользователей.
 * </p>
 */
@Component
public class JwtUtil {

    /**
     * Секретный ключ, используемый для подписи и проверки JWT-токенов.
     * <p>
     * Хранится в коде исключительно в учебных целях.
     * В реальных системах ключ должен храниться в переменных окружения
     * или в защищённом хранилище.
     * </p>
     */
    private final String SECRET = "modernprogrammingtechnologiesisinterestingandusefullstudentsloveitreadwritecodeenjoyaprogrammerslifeletusnotgetboredwithrestap";

    /**
     * Генерирует JWT-токен для указанного пользователя.
     *
     * @param userDetails объект {@link UserDetails}, содержащий имя пользователя и роли
     * @return сгенерированный JWT-токен в виде строки
     */
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 час
                .signWith(SignatureAlgorithm.HS512, SECRET)
                .compact();
    }

    /**
     * Извлекает имя пользователя из JWT-токена.
     *
     * @param token JWT-токен
     * @return имя пользователя, содержащееся в токене
     */
    public String extractUsername(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Проверяет, является ли токен действительным для указанного пользователя.
     * <p>
     * Сравнивает имя пользователя в токене с {@link UserDetails#getUsername()}
     * и проверяет срок действия токена.
     * </p>
     *
     * @param token       JWT-токен
     * @param userDetails ожидаемые данные пользователя
     * @return {@code true}, если токен действителен; {@code false} — если истёк или некорректен
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException ex) {
            // Просроченный, подделанный или повреждённый токен — недействителен
            return false;
        }
    }

    /**
     * Проверяет, истёк ли срок действия токена.
     *
     * @param token JWT-токен
     * @return {@code true}, если срок действия токена истёк; {@code false} — если ещё действителен
     */
    private boolean isTokenExpired(String token) {
        final Date expiration = Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
        return expiration.before(new Date());
    }
}
