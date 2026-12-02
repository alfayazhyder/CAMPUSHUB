package com.campushub.backend.config;

import com.campushub.backend.entity.User;
import com.campushub.backend.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
import java.util.Set;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final UserRepository users;
    public WebConfig(UserRepository users) { this.users = users; }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String route : Set.of("/", "/login", "/admin", "/staff", "/student")) {
            registry.addViewController(route).setViewName("forward:/index.html");
        }
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                var session = req.getSession(false);
                Long id = session == null ? null : (Long)session.getAttribute("memberId");
                User user = id == null ? null : users.findById(id).orElse(null);
                if (user == null) { res.setStatus(401); return false; }
                if (allowed(req, user)) return true;
                res.setStatus(403);
                return false;
            }
        }).addPathPatterns("/api/**").excludePathPatterns("/api/hello", "/api/auth/login");
    }

    private boolean allowed(HttpServletRequest req, User user) {
        String path = req.getServletPath();
        if (path.equals("/api/auth/logout") || "ADMIN".equals(user.getRole())) return true;
        String[] parts = path.split("/");
        if (parts.length < 3) return false;
        String resource = parts[2];
        return switch (user.getRole()) {
            case "TEACHER" -> Set.of("academic", "timetable", "exam-timetable").contains(resource);
            case "NON_TEACHER" -> Set.of("fees", "notices", "canteen").contains(resource);
            case "STUDENT" -> "GET".equals(req.getMethod()) &&
                (Set.of("notices", "canteen", "timetable", "exam-timetable").contains(resource) ||
                (Set.of("fees", "academic").contains(resource) && path.equals("/api/" + resource + "/student/" + user.getUsername())));
            default -> false;
        };
    }
}
