package lecture.eight.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Данные формы регистрации. Отдельный DTO вместо сущности {@code User},
 * чтобы через форму нельзя было передать роль (защита от mass assignment).
 */
public class RegisterForm {

    @NotBlank(message = "Введите email")
    @Email(message = "Некорректный email")
    private String email;

    @NotBlank(message = "Введите пароль")
    @Size(min = 6, max = 64, message = "Пароль от 6 до 64 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
