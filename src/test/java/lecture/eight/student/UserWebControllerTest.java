package lecture.eight.student;

import lecture.eight.student.model.Role;
import lecture.eight.student.model.User;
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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Интеграционные тесты панели управления пользователями (/users). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserWebControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void adminCannotOpenUserControl() throws Exception {
        mvc.perform(get("/users")).andExpect(redirectedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void superAdminSeesUsers() throws Exception {
        mvc.perform(get("/users").param("msg", "hello"))
                .andExpect(status().isOk())
                .andExpect(view().name("users"))
                .andExpect(model().attributeExists("users", "roleCounts", "assignableRoles"))
                .andExpect(model().attribute("message", "hello"))
                .andExpect(content().string(containsString("user@example.com")))
                .andExpect(content().string(containsString("это вы")));
    }

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void changeRole() throws Exception {
        User u = user("user@example.com");
        mvc.perform(post("/users/update").with(csrf())
                        .param("id", String.valueOf(u.getId())).param("role", "ADMIN"))
                .andExpect(redirectedUrl("/users"))
                .andExpect(flash().attributeExists("successMessage"));
        assertThat(user("user@example.com").getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void cannotGrantOrRevokeSuperAdmin() throws Exception {
        User u = user("user@example.com");
        mvc.perform(post("/users/update").with(csrf())
                        .param("id", String.valueOf(u.getId())).param("role", "SUPER_ADMIN"))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(user("user@example.com").getRole()).isEqualTo(Role.USER);

        User sa = user("superadmin@example.com");
        mvc.perform(post("/users/update").with(csrf())
                        .param("id", String.valueOf(sa.getId())).param("role", "USER"))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(user("superadmin@example.com").getRole()).isEqualTo(Role.SUPER_ADMIN);
    }

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void updateMissingUser() throws Exception {
        mvc.perform(post("/users/update").with(csrf()).param("id", "999999").param("role", "ADMIN"))
                .andExpect(flash().attribute("errorMessage", "Пользователь не найден"));
    }

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void deleteUser() throws Exception {
        User temp = userRepository.save(new User("temp@example.com", "hash"));
        mvc.perform(post("/users/delete/{id}", temp.getId()).with(csrf()))
                .andExpect(redirectedUrl("/users"))
                .andExpect(flash().attributeExists("successMessage"));
        assertThat(userRepository.existsByEmail("temp@example.com")).isFalse();
    }

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void cannotDeleteSuperAdminOrSelf() throws Exception {
        User sa = user("superadmin@example.com");
        mvc.perform(post("/users/delete/{id}", sa.getId()).with(csrf()))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(userRepository.existsById(sa.getId())).isTrue();
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "SUPER_ADMIN")
    void cannotDeleteYourself() throws Exception {
        User self = user("admin@example.com");
        mvc.perform(post("/users/delete/{id}", self.getId()).with(csrf()))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(userRepository.existsById(self.getId())).isTrue();
    }

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void deleteMissingUser() throws Exception {
        mvc.perform(post("/users/delete/{id}", 999_999).with(csrf()))
                .andExpect(flash().attribute("errorMessage", "Пользователь не найден"));
    }
}
