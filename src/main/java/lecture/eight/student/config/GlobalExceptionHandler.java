package lecture.eight.student.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Map;

// Общий обработчик ошибок: для API отдаёт JSON, для сайта — страницу error.html
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ошибки доступа отдаём Spring Security, чтобы был 403/401, а не 500
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void rethrowSecurityException(RuntimeException ex) {
        throw ex;
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public Object handleNotFound(Exception ex, HttpServletRequest request) {
        log.warn("Не найдено: {} {}", request.getMethod(), request.getRequestURI());
        return build(request, HttpStatus.NOT_FOUND, "Страница не найдена: " + request.getRequestURI());
    }

    // запрос не тем методом (например, GET вместо POST) -> 405, а не 500
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Object handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("Неподдерживаемый метод: {} {}", request.getMethod(), request.getRequestURI());
        return build(request, HttpStatus.METHOD_NOT_ALLOWED, "Метод " + request.getMethod() + " здесь не поддерживается");
    }

    // неправильные данные в запросе к API -> 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .sorted()
                .reduce((a, b) -> a + "; " + b)
                .orElse("Некорректные данные");
        log.warn("Некорректные данные {} {}: {}", request.getMethod(), request.getRequestURI(), message);
        return build(request, HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(Exception.class)
    public Object handleException(Exception ex, HttpServletRequest request) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Внутренняя ошибка сервера";
        log.error("Ошибка при обработке {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(request, HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    // для /api/ отвечаем JSON, для страниц показываем error.html
    private Object build(HttpServletRequest request, HttpStatus status, String message) {
        if (request.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(status).body(Map.of("error", message));
        }
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("message", message);
        mav.addObject("path", request.getRequestURI());
        mav.addObject("timestamp", LocalDateTime.now().withNano(0));
        return mav;
    }
}
