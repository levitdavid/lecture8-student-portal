package lecture.eight.student.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.Principal;
import java.util.UUID;

// Пишет в лог каждый запрос: метод, адрес, статус, время и пользователя.
// requestId кладётся в MDC и выводится во всех строках лога этого запроса.
// Порядок 0 — фильтр работает после Spring Security (-100), поэтому пользователь уже известен.
@Component
@Order(0)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/css/") || uri.startsWith("/js/") || uri.equals("/favicon.ico")
                || uri.startsWith("/swagger-ui/") || uri.startsWith("/v3/api-docs") || uri.startsWith("/h2-console");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        MDC.put("requestId", UUID.randomUUID().toString().substring(0, 8));
        try {
            chain.doFilter(request, response);
        } finally {
            long ms = System.currentTimeMillis() - start;
            Principal user = request.getUserPrincipal();
            int status = response.getStatus();
            String line = "{} {} -> {} ({} мс, пользователь: {})";
            Object[] args = {request.getMethod(), request.getRequestURI(), status, ms,
                    user != null ? user.getName() : "аноним"};
            if (status >= 500) {
                log.error(line, args);
            } else if (status >= 400) {
                log.warn(line, args);
            } else {
                log.info(line, args);
            }
            MDC.remove("requestId");
        }
    }
}
