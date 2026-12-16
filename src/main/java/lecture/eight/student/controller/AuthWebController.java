package lecture.eight.student.controller;

import jakarta.validation.Valid;
import lecture.eight.student.dto.RegisterForm;
import lecture.eight.student.model.User;
import lecture.eight.student.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

// Страницы входа и регистрации
@Controller
public class AuthWebController {

    private final UserService userService;

    public AuthWebController(UserService userService) {
        this.userService = userService;
    }

    // убираем пробелы по краям во всех полях формы
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("form") RegisterForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes ra) {
        if (!bindingResult.hasFieldErrors("password") && !bindingResult.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Пароли не совпадают");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }
        // роль из формы не берём, в сервисе всегда ставится USER
        User user = new User(form.getEmail().toLowerCase(Locale.ROOT), form.getPassword());
        if (!userService.register(user)) {
            model.addAttribute("error", "Пользователь с таким адресом уже существует");
            return "register";
        }
        ra.addFlashAttribute("successMessage", "Регистрация прошла успешно — войдите в систему");
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }
}
