package lecture.eight.student;

import lecture.eight.student.model.User;
import lecture.eight.student.repository.UserRepository;
import lecture.eight.student.service.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Модульные тесты сервиса пользователей: шифрование пароля при сохранении. */
class UserServiceImplTest {

    private final UserRepository repo = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UserServiceImpl service = new UserServiceImpl(repo, encoder);

    UserServiceImplTest() {
        when(encoder.encode(any())).thenAnswer(i -> "ENC(" + i.getArgument(0) + ")");
        when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void saveNewUserEncodesPassword() {
        User u = new User("n@example.com", "raw");
        assertThat(service.save(u).getPassword()).isEqualTo("ENC(raw)");
    }

    @Test
    void saveExistingUserEncodesNewPassword() {
        User stored = new User("e@example.com", "HASH");
        stored.setId(1L);
        when(repo.findById(1L)).thenReturn(Optional.of(stored));

        User incoming = new User("e@example.com", "newRaw");
        incoming.setId(1L);
        assertThat(service.save(incoming).getPassword()).isEqualTo("ENC(newRaw)");
    }
}
