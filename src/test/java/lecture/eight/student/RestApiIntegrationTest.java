package lecture.eight.student;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lecture.eight.student.model.Role;
import lecture.eight.student.model.User;
import lecture.eight.student.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Сквозные тесты REST API: вход через /api/auth/login, JWT в заголовке,
 * права ролей на /api/students и /api/users.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RestApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String bearer(String email) throws Exception {
        String token = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(token.split("\\.")).hasSize(3);
        return "Bearer " + token;
    }

    // ---------- Аутентификация ----------

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.com\",\"password\":\"nope\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void requestWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void requestWithInvalidTokenReturns401() throws Exception {
        mvc.perform(get("/api/students").header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid or expired token"));
    }

    @Test
    void invalidTokenOnWebPageIsTreatedAsAnonymous() throws Exception {
        mvc.perform(get("/students").header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
                .andExpect(redirectedUrl("/login"));
    }

    // ---------- Студенты ----------

    @Test
    void userCanListStudentsButNotModify() throws Exception {
        String auth = bearer("user@example.com");
        mvc.perform(get("/api/students").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
        mvc.perform(post("/api/students").header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Hack\",\"surname\":\"Er\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"));
        mvc.perform(get("/api/students/1").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminFullCrud() throws Exception {
        String auth = bearer("admin@example.com");

        String body = mvc.perform(post("/api/students").header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rest\",\"surname\":\"Created\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        mvc.perform(get("/api/students/{id}", id).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.surname").value("Created"));

        mvc.perform(put("/api/students/{id}", id).header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rest\",\"surname\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.surname").value("Updated"));

        mvc.perform(delete("/api/students/{id}", id).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/students/{id}", id).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNotFound());
    }

    @Test
    void superAdminCanAlsoManageStudents() throws Exception {
        mvc.perform(post("/api/students").header(HttpHeaders.AUTHORIZATION, bearer("superadmin@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Super\",\"surname\":\"Admin\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void invalidStudentBodyReturns400() throws Exception {
        mvc.perform(post("/api/students").header(HttpHeaders.AUTHORIZATION, bearer("admin@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"surname\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("name")));
    }

    // ---------- Пользователи ----------

    @Test
    void usersApiIsOnlyForSuperAdmin() throws Exception {
        mvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, bearer("admin@example.com")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, bearer("user@example.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void superAdminListsUsersWithoutPasswordHashes() throws Exception {
        String json = mvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, bearer("superadmin@example.com")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode users = objectMapper.readTree(json);
        assertThat(users.size()).isGreaterThanOrEqualTo(3);
        users.forEach(u -> assertThat(u.has("password")).isFalse());
    }

    @Test
    void superAdminChangesRoleAndDeletesUser() throws Exception {
        String auth = bearer("superadmin@example.com");
        User temp = new User("api.temp@example.com", "hash");
        temp = userRepository.save(temp);

        mvc.perform(put("/api/users/{id}/role", temp.getId()).param("role", "ADMIN")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk());
        assertThat(userRepository.findById(temp.getId())).get()
                .extracting(User::getRole).isEqualTo(Role.ADMIN);

        mvc.perform(delete("/api/users/{id}", temp.getId()).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk());
        assertThat(userRepository.existsById(temp.getId())).isFalse();

        mvc.perform(delete("/api/users/{id}", temp.getId()).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/users/{id}/role", 999_999).param("role", "ADMIN")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNotFound());
    }

    // ---------- Документация ----------

    @Test
    void openApiDocsArePublic() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/students']").exists());
    }
}
