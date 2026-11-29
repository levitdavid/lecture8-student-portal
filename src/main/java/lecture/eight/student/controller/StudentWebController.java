package lecture.eight.student.controller;

import jakarta.validation.Valid;
import lecture.eight.student.model.Student;
import lecture.eight.student.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Веб-интерфейс списка студентов (Thymeleaf).
 * Просмотр доступен всем вошедшим пользователям, изменения — ADMIN и SUPER_ADMIN
 * (правила заданы в {@link lecture.eight.student.config.SecurityConfig}).
 */
@Controller
@RequestMapping("/students")
public class StudentWebController {

    private final StudentService studentService;

    public StudentWebController(StudentService studentService) {
        this.studentService = studentService;
    }

    /** Список студентов с необязательным поиском {@code ?q=}. */
    @GetMapping
    public String listStudents(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("students", studentService.search(q));
        model.addAttribute("totalCount", studentService.findAll().size());
        model.addAttribute("q", q);
        if (!model.containsAttribute("student")) {
            model.addAttribute("student", new Student());
        }
        return "students";
    }

    /** Отдельная форма добавления студента. */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        return "student_form";
    }

    /** Отдельная форма редактирования студента. */
    @GetMapping("/{id}/form")
    public String showEditForm(@PathVariable long id, Model model, RedirectAttributes ra) {
        Student student = studentService.findById(id);
        if (student == null) {
            ra.addFlashAttribute("errorMessage", "Студент с id " + id + " не найден");
            return "redirect:/students";
        }
        model.addAttribute("student", student);
        return "student_form";
    }

    /** Режим редактирования прямо в таблице. */
    @GetMapping("/edit/{id}")
    public String editStudent(@PathVariable long id, Model model, RedirectAttributes ra) {
        Student student = studentService.findById(id);
        if (student == null) {
            ra.addFlashAttribute("errorMessage", "Студент с id " + id + " не найден");
            return "redirect:/students";
        }
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("totalCount", studentService.findAll().size());
        model.addAttribute("student", student);
        model.addAttribute("editingId", id);
        return "students";
    }

    /** Создание и обновление студента (id = 0 — новый). */
    @PostMapping({"/add", "/save"})
    public String saveStudent(@Valid @ModelAttribute("student") Student student,
                              BindingResult bindingResult,
                              @RequestParam(name = "source", required = false) String source,
                              Model model,
                              RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            if ("form".equals(source)) {
                return "student_form";
            }
            model.addAttribute("students", studentService.findAll());
            model.addAttribute("totalCount", studentService.findAll().size());
            if (student.getId() != 0) {
                model.addAttribute("editingId", student.getId());
            }
            return "students";
        }
        boolean isNew = student.getId() == 0;
        Student saved = studentService.save(student);
        ra.addFlashAttribute("successMessage", isNew
                ? "Студент " + saved.getName() + " " + saved.getSurname() + " добавлен"
                : "Изменения сохранены");
        return "redirect:/students";
    }

    /** Удаление студента (только POST — защита от случайных переходов по ссылке и CSRF). */
    @PostMapping("/delete/{id}")
    public String deleteStudent(@PathVariable long id, RedirectAttributes ra) {
        Student student = studentService.findById(id);
        if (student == null) {
            ra.addFlashAttribute("errorMessage", "Студент с id " + id + " не найден");
        } else {
            studentService.deleteById(id);
            ra.addFlashAttribute("successMessage",
                    "Студент " + student.getName() + " " + student.getSurname() + " удалён");
        }
        return "redirect:/students";
    }
}
