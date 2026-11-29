package lecture.eight.student;

import lecture.eight.student.model.Student;
import lecture.eight.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Интеграционные тесты веб-интерфейса студентов: реальные шаблоны Thymeleaf,
 * реальная цепочка Spring Security и база H2. Каждый тест откатывается (@Transactional).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentWebControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private StudentRepository studentRepository;

    private Student createStudent(String name, String surname) {
        Student s = new Student();
        s.setName(name);
        s.setSurname(surname);
        return studentRepository.save(s);
    }

    // ---------- Доступ ----------

    @Test
    void anonymousUserIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/students"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void rootRedirectsToStudents() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void userSeesListWithoutEditControls() throws Exception {
        mvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attributeExists("students", "totalCount", "student"))
                .andExpect(content().string(containsString("Petrov")))
                .andExpect(content().string(containsString("Только просмотр")))
                .andExpect(content().string(not(containsString("Добавить студента"))));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void userCannotModifyStudents() throws Exception {
        mvc.perform(post("/students/save").with(csrf()).param("name", "X").param("surname", "Y"))
                .andExpect(redirectedUrl("/access-denied"));
        mvc.perform(post("/students/delete/1").with(csrf()))
                .andExpect(redirectedUrl("/access-denied"));
        mvc.perform(get("/students/add"))
                .andExpect(redirectedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void accessDeniedPageReturns403() throws Exception {
        mvc.perform(get("/access-denied"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("access-denied"));
    }

    // ---------- Поиск ----------

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void searchFiltersStudents() throws Exception {
        mvc.perform(get("/students").param("q", "petr"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("students", hasSize(1)))
                .andExpect(model().attribute("q", "petr"));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = "USER")
    void searchWithoutResultsShowsEmptyState() throws Exception {
        mvc.perform(get("/students").param("q", "zzz-nobody"))
                .andExpect(model().attribute("students", hasSize(0)))
                .andExpect(content().string(containsString("Никого не нашли")));
    }

    // ---------- Добавление ----------

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void adminSeesEditControls() throws Exception {
        mvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Добавить студента")))
                .andExpect(content().string(containsString("Можно редактировать")));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void adminAddsStudent() throws Exception {
        mvc.perform(post("/students/save").with(csrf())
                        .param("id", "0").param("name", "  Anna ").param("surname", "Smirnova"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attribute("successMessage", containsString("Anna Smirnova")));

        assertThat(studentRepository.findAll())
                .anyMatch(s -> "Anna".equals(s.getName()) && "Smirnova".equals(s.getSurname()));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void addViaLegacyAddEndpointWorks() throws Exception {
        mvc.perform(post("/students/add").with(csrf()).param("name", "Legacy").param("surname", "Path"))
                .andExpect(redirectedUrl("/students"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/students/save").param("name", "No").param("surname", "Csrf"))
                .andExpect(redirectedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void invalidStudentShowsValidationErrors() throws Exception {
        mvc.perform(post("/students/save").with(csrf()).param("id", "0").param("name", "").param("surname", " "))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attributeHasFieldErrors("student", "name", "surname"))
                .andExpect(content().string(containsString("Введите имя")));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void invalidEditKeepsEditMode() throws Exception {
        Student s = createStudent("Edit", "Me");
        mvc.perform(post("/students/save").with(csrf())
                        .param("id", String.valueOf(s.getId())).param("name", "").param("surname", "Me"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("editingId", s.getId()));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void invalidStudentOnStandaloneFormReturnsForm() throws Exception {
        mvc.perform(post("/students/save").with(csrf()).param("source", "form").param("name", "").param("surname", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("student_form"));
    }

    // ---------- Редактирование ----------

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void standaloneAddForm() throws Exception {
        mvc.perform(get("/students/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("student_form"))
                .andExpect(content().string(containsString("Новый студент")));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void standaloneEditForm() throws Exception {
        Student s = createStudent("Form", "Edit");
        mvc.perform(get("/students/{id}/form", s.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("student_form"))
                .andExpect(content().string(containsString("Изменить данные студента")));
        mvc.perform(get("/students/{id}/form", 999_999))
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void inlineEditFlow() throws Exception {
        Student s = createStudent("Old", "Name");

        mvc.perform(get("/students/edit/{id}", s.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attribute("editingId", s.getId()));

        mvc.perform(post("/students/save").with(csrf())
                        .param("id", String.valueOf(s.getId())).param("name", "New").param("surname", "Name"))
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attribute("successMessage", "Изменения сохранены"));

        assertThat(studentRepository.findById(s.getId())).get().extracting(Student::getName).isEqualTo("New");
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void editMissingStudentRedirectsWithError() throws Exception {
        mvc.perform(get("/students/edit/{id}", 999_999))
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    // ---------- Удаление ----------

    @Test
    @WithMockUser(username = "superadmin@example.com", roles = "SUPER_ADMIN")
    void deleteStudent() throws Exception {
        Student s = createStudent("Delete", "Me");
        mvc.perform(post("/students/delete/{id}", s.getId()).with(csrf()))
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attribute("successMessage", containsString("удалён")));
        assertThat(studentRepository.existsById(s.getId())).isFalse();
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void deleteMissingStudentShowsError() throws Exception {
        mvc.perform(post("/students/delete/{id}", 999_999).with(csrf()))
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void deleteViaGetIsNotAllowed() throws Exception {
        Student s = createStudent("Get", "Delete");
        mvc.perform(get("/students/delete/{id}", s.getId()));
        assertThat(studentRepository.existsById(s.getId())).isTrue();
    }
}
