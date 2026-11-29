package lecture.eight.student;

import lecture.eight.student.model.Role;
import lecture.eight.student.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Вход, выход, регистрация и общие страницы. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthWebControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void loginAndRegisterPagesArePublic() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("Student Portal")));
        mvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("form"));
    }

    @Test
    void staticResourcesArePublic() throws Exception {
        mvc.perform(get("/css/app.css")).andExpect(status().isOk());
        mvc.perform(get("/js/app.js")).andExpect(status().isOk());
    }

    @Test
    void formLoginSuccess() throws Exception {
        mvc.perform(formLogin("/login").user("admin@example.com").password("password"))
                .andExpect(redirectedUrl("/students"))
                .andExpect(authenticated().withRoles("ADMIN"));
    }

    @Test
    void formLoginFailure() throws Exception {
        mvc.perform(formLogin("/login").user("admin@example.com").password("wrong"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    @WithMockUser
    void logoutRedirectsToLogin() throws Exception {
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void registerSuccessCreatesUserWithRoleUser() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", "  New.Student@Example.com ")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret1")
                        .param("role", "SUPER_ADMIN")) // попытка подсунуть роль игнорируется
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("successMessage"));

        var user = userRepository.findByEmail("new.student@example.com").orElseThrow();
        assertThat(user.getRole()).isEqualTo(Role.USER);
        assertThat(user.getPassword()).isNotEqualTo("secret1").startsWith("$2");
    }

    @Test
    void registeredUserCanLogIn() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("email", "login.me@example.com")
                .param("password", "secret1")
                .param("confirmPassword", "secret1"));
        mvc.perform(formLogin("/login").user("login.me@example.com").password("secret1"))
                .andExpect(authenticated().withRoles("USER"));
    }

    @Test
    void registerDuplicateEmailShowsError() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", "user@example.com")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret1"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("error", containsString("уже существует")));
    }

    @Test
    void registerPasswordMismatch() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", "x@example.com")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret2"))
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "confirmPassword"))
                .andExpect(content().string(containsString("Пароли не совпадают")));
    }

    @Test
    void registerInvalidEmailAndShortPassword() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", "not-an-email")
                        .param("password", "123")
                        .param("confirmPassword", "123"))
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "email", "password"));
    }

    @Test
    @WithMockUser
    void unknownPageReturns404() throws Exception {
        mvc.perform(get("/no-such-page"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("Страница не найдена")));
    }
}
