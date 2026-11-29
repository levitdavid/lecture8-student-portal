package lecture.eight.student;

import lecture.eight.student.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Модульные тесты генерации и проверки JWT. */
class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil();
    private final UserDetails alice = User.withUsername("alice@example.com").password("x").roles("USER").build();
    private final UserDetails bob = User.withUsername("bob@example.com").password("x").roles("USER").build();

    @Test
    void generatedTokenContainsUsernameAndIsValid() {
        String token = jwtUtil.generateToken(alice);
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("alice@example.com");
        assertThat(jwtUtil.validateToken(token, alice)).isTrue();
    }

    @Test
    void tokenOfAnotherUserIsNotValid() {
        String token = jwtUtil.generateToken(alice);
        assertThat(jwtUtil.validateToken(token, bob)).isFalse();
    }

    @Test
    void tamperedOrGarbageTokenIsNotValid() {
        String token = jwtUtil.generateToken(alice);
        String tampered = token.substring(0, token.length() - 3) + "abc";
        assertThat(jwtUtil.validateToken(tampered, alice)).isFalse();
        assertThat(jwtUtil.validateToken("not-a-jwt", alice)).isFalse();
    }

    @Test
    void extractUsernameFromGarbageThrows() {
        assertThatThrownBy(() -> jwtUtil.extractUsername("garbage")).isInstanceOf(RuntimeException.class);
    }
}
