package lecture.eight.student.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Главная страница и страница "доступ запрещён"
@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "redirect:/students";
    }

    // сюда перенаправляет CustomAccessDeniedHandler
    @GetMapping("/access-denied")
    public String accessDenied(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return "access-denied";
    }
}
