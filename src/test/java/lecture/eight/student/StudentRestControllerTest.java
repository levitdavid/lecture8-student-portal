package lecture.eight.student.controller;

import lecture.eight.student.config.JwtAuthenticationFilter;
import lecture.eight.student.model.Student;
import lecture.eight.student.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Модульные тесты REST-контроллера {@link StudentRestController}.
 * <p>
 * Покрываются CRUD-эндпоинты, корректные HTTP-коды и форматы ответов.
 * Веб-слой поднимается изолированно с помощью {@link WebMvcTest}, сервис мокируется.
 * Безопасность на фильтрах отключена для упрощения (см. {@link AutoConfigureMockMvc#addFilters()}).
 * Для корректной инициализации контекста мокируется {@link JwtAuthenticationFilter}.
 * </p>
 */
@WebMvcTest(StudentRestController.class)
@AutoConfigureMockMvc(addFilters = false)
public class StudentRestControllerTest {

    /** Инструмент для эмуляции HTTP-вызовов к контроллеру. */
    @Autowired
    private MockMvc mvc;

    /** Мок сервиса студентов; реальная бизнес-логика не используется. */
    @MockitoBean
    private StudentService studentService;

    /** Мок фильтра JWT — предотвращает создание реального бина в контексте среза MVC. */
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * GET /api/students — успешное получение списка студентов.
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllStudents_ok() throws Exception {
        when(studentService.findAll()).thenReturn(List.of(new Student()));
        mvc.perform(get("/api/students").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    /**
     * GET /api/students/{id} — найден.
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void getStudentById_found() throws Exception {
        Student s = new Student();
        s.setId(1L);
        s.setName("Alice");
        s.setSurname("Smith");
        when(studentService.findById(1L)).thenReturn(s);

        mvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.surname").value("Smith"));
    }

    /**
     * GET /api/students/{id} — не найден (404).
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void getStudentById_notFound() throws Exception {
        when(studentService.findById(99L)).thenReturn(null);
        mvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound());
    }

    /**
     * POST /api/students — создание нового (201).
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void addStudent_created() throws Exception {
        Student saved = new Student();
        saved.setId(10L);
        saved.setName("Bob");
        saved.setSurname("Brown");
        when(studentService.save(any(Student.class))).thenReturn(saved);

        mvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bob\",\"surname\":\"Brown\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L));
    }

    /**
     * PUT /api/students/{id} — обновление существующего (200).
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStudent_found() throws Exception {
        Student existing = new Student();
        existing.setId(5L);
        when(studentService.findById(5L)).thenReturn(existing);
        when(studentService.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        mvc.perform(put("/api/students/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New\",\"surname\":\"Name\"}"))
                .andExpect(status().isOk());
    }

    /**
     * PUT /api/students/{id} — не найден (404).
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStudent_notFound() throws Exception {
        when(studentService.findById(55L)).thenReturn(null);

        mvc.perform(put("/api/students/55")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"surname\":\"Y\"}"))
                .andExpect(status().isNotFound());
    }

    /**
     * DELETE /api/students/{id} — удаление существующего (204).
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteStudent_ok() throws Exception {
        Student existing = new Student();
        existing.setId(3L);
        when(studentService.findById(3L)).thenReturn(existing);

        mvc.perform(delete("/api/students/3"))
                .andExpect(status().isNoContent());
    }

    /**
     * DELETE /api/students/{id} — не найден (404).
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteStudent_notFound() throws Exception {
        when(studentService.findById(404L)).thenReturn(null);

        mvc.perform(delete("/api/students/404"))
                .andExpect(status().isNotFound());
    }
}
