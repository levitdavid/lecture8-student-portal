package lecture.eight.student.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lecture.eight.student.config.JwtAuthenticationFilter;
import lecture.eight.student.model.Student;
import lecture.eight.student.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.AbstractView;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Модульные тесты веб-контроллера {@link StudentWebController} с шаблонами Thymeleaf.
 * <p>
 * Проверяются имена представлений и содержимое модели. Фильтры безопасности отключены,
 * JWT-фильтр замокан.
 * </p>
 */
@WebMvcTest(StudentWebController.class)
@AutoConfigureMockMvc(addFilters = false)
public class StudentWebControllerTest {

    /** Инструмент имитации HTTP-вызовов к MVC-контроллерам. */
    @Autowired
    private MockMvc mvc;

    /** Мок сервиса студентов. */
    @MockitoBean
    private StudentService studentService;

    /** Мок JWT-фильтра. */
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * GET /students — отображение списка студентов и формы добавления.
     */
    @Test
    void listStudents_rendersViewWithModel() throws Exception {
        when(studentService.findAll()).thenReturn(List.of(new Student()));

        mvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attributeExists("students"))
                .andExpect(model().attributeExists("student"));
    }


    /**
     * POST /students/add — успешное добавление и редирект на список.
     */
    @Test
    void addStudent_redirects() throws Exception {
        when(studentService.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/students/add").param("name", "Alice").param("surname", "Smith"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"));
    }

    /**
     * GET /students/delete/{id} — удаление и редирект на список.
     */
    @Test
    void deleteStudent_redirects() throws Exception {
        mvc.perform(get("/students/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"));
    }

    /**
     * GET /students/edit/{id} — просмотр страницы со включённым режимом редактирования.
     */
    @Test
    void editStudent_rendersViewWithEditingId() throws Exception {
        Student s = new Student();
        s.setId(5L);
        s.setName("N");
        s.setSurname("S");
        when(studentService.findAll()).thenReturn(List.of(s));
        when(studentService.findById(5L)).thenReturn(s);

        mvc.perform(get("/students/edit/5"))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attributeExists("students"))
                .andExpect(model().attributeExists("student"))
                .andExpect(model().attributeExists("editingId"));
    }

    /**
     * POST /students/save — сохранение изменений и редирект на список.
     */
    @Test
    void saveStudent_redirects() throws Exception {
        when(studentService.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/students/save").param("id", "5").param("name", "X").param("surname", "Y"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"));
    }
}
