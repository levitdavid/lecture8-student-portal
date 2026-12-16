package lecture.eight.student.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lecture.eight.student.model.Role;
import lecture.eight.student.model.User;
import lecture.eight.student.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

// Страница управления пользователями, только для SUPER_ADMIN
@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class UserWebController {

    private static final Logger log = LoggerFactory.getLogger(UserWebController.class);

    private final UserRepository userRepository;

    public UserWebController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String userPage(Model model, @RequestParam(required = false) String msg) {
        List<User> users = userRepository.findAll();
        Map<Role, Long> counts = Arrays.stream(Role.values())
                .collect(Collectors.toMap(Function.identity(),
                        r -> users.stream().filter(u -> u.getRole() == r).count(),
                        (a, b) -> a, () -> new EnumMap<>(Role.class)));
        model.addAttribute("users", users);
        model.addAttribute("roleCounts", counts);
        model.addAttribute("assignableRoles", List.of(Role.USER, Role.ADMIN));
        model.addAttribute("message", msg);
        return "users";
    }

    // смена роли; SUPER_ADMIN через сайт не назначается и не снимается
    @PostMapping("/update")
    public String updateRole(@RequestParam Long id,
                             @RequestParam Role role,
                             RedirectAttributes ra) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            ra.addFlashAttribute("errorMessage", "Пользователь не найден");
        } else if (optionalUser.get().getRole() == Role.SUPER_ADMIN || role == Role.SUPER_ADMIN) {
            ra.addFlashAttribute("errorMessage", "Роль SUPER_ADMIN нельзя назначить или снять через интерфейс");
        } else {
            User user = optionalUser.get();
            user.setRole(role);
            userRepository.save(user);
            log.info("Роль пользователя {} изменена на {}", user.getEmail(), role);
            ra.addFlashAttribute("successMessage", "Роль " + user.getEmail() + " изменена на " + role);
        }
        return "redirect:/users";
    }

    // удаление пользователя; себя и SUPER_ADMIN удалить нельзя
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, Authentication authentication, RedirectAttributes ra) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            ra.addFlashAttribute("errorMessage", "Пользователь не найден");
        } else if (optionalUser.get().getRole() == Role.SUPER_ADMIN
                || optionalUser.get().getEmail().equals(authentication.getName())) {
            ra.addFlashAttribute("errorMessage", "Нельзя удалить SUPER_ADMIN или самого себя");
        } else {
            userRepository.deleteById(id);
            log.info("Пользователь {} удалён администратором {}", optionalUser.get().getEmail(), authentication.getName());
            ra.addFlashAttribute("successMessage", "Пользователь " + optionalUser.get().getEmail() + " удалён");
        }
        return "redirect:/users";
    }
}
