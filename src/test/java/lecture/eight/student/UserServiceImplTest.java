package lecture.eight.student;

import lecture.eight.student.model.Role;
import lecture.eight.student.model.User;
import lecture.eight.student.repository.UserRepository;
import lecture.eight.student.service.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Модульные тесты сервиса пользователей: регистрация и работа с паролями. */
class UserServiceImplTest {

    private final UserRepository repo = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UserServiceImpl service = new UserServiceImpl(repo, encoder);

    UserServiceImplTest() {
        when(encoder.encode(any())).thenAnswer(i -> "ENC(" + i.getArgument(0) + ")");
        when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
    }

    private User existing(long id, String hash) {
        User u = new User("e@example.com", hash);
        u.setId(id);
        return u;
    }

    @Test
    void registerRejectsNullUserOrEmail() {
        assertThat(service.register(null)).isFalse();
        assertThat(service.register(new User())).isFalse();
        verify(repo, never()).save(any());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(repo.existsByEmail("dup@example.com")).thenReturn(true);
        assertThat(service.register(new User("dup@example.com", "pw"))).isFalse();
    }

    @Test
    void registerEncodesPasswordAndForcesRoleUser() {
        User u = new User("new@example.com", "pw");
        u.setRole(Role.SUPER_ADMIN);
        assertThat(service.register(u)).isTrue();
        assertThat(u.getPassword()).isEqualTo("ENC(pw)");
        assertThat(u.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void registerKeepsBlankPassword() {
        User u = new User("blank@example.com", " ");
        assertThat(service.register(u)).isTrue();
        assertThat(u.getPassword()).isEqualTo(" ");
    }

    @Test
    void saveNewUserEncodesPassword() {
        User u = new User("n@example.com", "raw");
        assertThat(service.save(u).getPassword()).isEqualTo("ENC(raw)");
    }

    @Test
    void saveExistingKeepsHashWhenPasswordBlankOrSame() {
        when(repo.findById(1L)).thenReturn(Optional.of(existing(1, "HASH")));

        User blank = existing(1, "");
        assertThat(service.save(blank).getPassword()).isEqualTo("HASH");

        User same = existing(1, "HASH");
        assertThat(service.save(same).getPassword()).isEqualTo("HASH");
    }

    @Test
    void saveExistingEncodesNewPassword() {
        when(repo.findById(1L)).thenReturn(Optional.of(existing(1, "HASH")));
        assertThat(service.save(existing(1, "newRaw")).getPassword()).isEqualTo("ENC(newRaw)");
    }

    @Test
    void saveWithUnknownIdBehavesLikeCreate() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        assertThat(service.save(existing(9, "raw")).getPassword()).isEqualTo("ENC(raw)");
    }

    @Test
    void lookupsDelegateToRepository() {
        User u = existing(3, "h");
        when(repo.findByEmail("e@example.com")).thenReturn(Optional.of(u));
        when(repo.findByEmail("none@example.com")).thenReturn(Optional.empty());
        when(repo.findById(3L)).thenReturn(Optional.of(u));
        when(repo.findAll()).thenReturn(List.of(u));
        when(repo.existsByEmail("e@example.com")).thenReturn(true);

        assertThat(service.findByEmail("e@example.com")).isSameAs(u);
        assertThat(service.findByEmail("none@example.com")).isNull();
        assertThat(service.findById(3L)).isSameAs(u);
        assertThat(service.findById(4L)).isNull();
        assertThat(service.findAll()).containsExactly(u);
        assertThat(service.existsByEmail("e@example.com")).isTrue();

        service.deleteById(3L);
        verify(repo).deleteById(3L);
    }
}
