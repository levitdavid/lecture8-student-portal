package lecture.eight.student;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

// Проверяем, что нужные события попадают в лог
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class LoggingTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void requestIsLogged(CapturedOutput output) throws Exception {
        mvc.perform(get("/students"));
        assertThat(output).contains("GET /students -> 200").contains("пользователь: user@example.com");
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void addingStudentIsLogged(CapturedOutput output) throws Exception {
        mvc.perform(post("/students/save").with(csrf()).param("name", "Log").param("surname", "Test"));
        assertThat(output).contains("Добавлен студент").contains("Log Test");
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void accessDeniedIsLogged(CapturedOutput output) throws Exception {
        mvc.perform(get("/users"));
        assertThat(output).contains("Доступ запрещён: GET /users");
    }
}
