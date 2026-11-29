package lecture.eight.student;

import lecture.eight.student.config.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Модульные тесты обработчика ошибок: JSON для API, страница для веба. */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void apiErrorsAreJson() {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/students");
        Object result = handler.handleException(new IllegalStateException("boom"), req);
        assertThat(result).isInstanceOf(ResponseEntity.class);
        ResponseEntity<?> response = (ResponseEntity<?>) result;
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo(Map.of("error", "boom"));
    }

    @Test
    void webErrorsRenderErrorPage() {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/students");
        ModelAndView mav = (ModelAndView) handler.handleException(new RuntimeException(), req);
        assertThat(mav.getViewName()).isEqualTo("error");
        assertThat(mav.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(mav.getModel()).containsEntry("message", "Внутренняя ошибка сервера")
                .containsEntry("path", "/students");
    }

    @Test
    void notFoundForApi() {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/nothing");
        ResponseEntity<?> response = (ResponseEntity<?>) handler.handleNotFound(new RuntimeException(), req);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void securityExceptionsAreRethrown() {
        assertThatThrownBy(() -> handler.rethrowSecurityException(new AccessDeniedException("no")))
                .isInstanceOf(AccessDeniedException.class);
    }
}
