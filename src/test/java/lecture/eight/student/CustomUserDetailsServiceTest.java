package lecture.eight.student;

import lecture.eight.student.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Проверяем загрузку пользователя из базы для Spring Security
@SpringBootTest
class CustomUserDetailsServiceTest {

    @Autowired
    private CustomUserDetailsService service;

    @Test
    void loadsUserWithRolePrefix() {
        UserDetails details = service.loadUserByUsername("superadmin@example.com");
        assertThat(details.getUsername()).isEqualTo("superadmin@example.com");
        assertThat(details.getAuthorities()).extracting(Object::toString).containsExactly("ROLE_SUPER_ADMIN");
    }

    @Test
    void unknownUserThrows() {
        assertThatThrownBy(() -> service.loadUserByUsername("ghost@example.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
