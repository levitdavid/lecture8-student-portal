package lecture.eight.student.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Тело запроса для входа через API
public class LoginRequest {

    @Schema(example = "admin@example.com")
    private String email;

    @Schema(example = "password")
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
