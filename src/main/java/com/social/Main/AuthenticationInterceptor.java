package com.social.Main.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        // Rutas públicas que no requieren autenticación
        if (isPublicRoute(requestURI)) {
            return true;
        }

        // Verificar si el usuario está en sesión
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("UsuarioActual") != null) {
            // Usuario autenticado, permitir acceso
            return true;
        }

        // Usuario no autenticado, redirigir al login
        logger.warn("Intento de acceso a ruta protegida sin autenticación: {}", requestURI);
        response.sendRedirect("/");  // Redirigir a la página de login
        return false;
    }

    private boolean isPublicRoute(String requestURI) {
        // Lista de rutas públicas que no requieren autenticación
        return requestURI.equals("/") ||
                requestURI.equals("/login") ||
                requestURI.equals("/registrarvista") ||
                requestURI.equals("/register") ||
                requestURI.startsWith("/css/") ||
                requestURI.startsWith("/js/") ||
                requestURI.startsWith("/img/") ||
                requestURI.startsWith("/error");
    }
}
