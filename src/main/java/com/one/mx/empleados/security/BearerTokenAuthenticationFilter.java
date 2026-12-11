package com.one.mx.empleados.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Autentica las solicitudes a la API mediante un token Bearer compartido.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: filtro de seguridad.
 */
public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String EMPLOYEES_API_PATH = "/employees";
    private static final String API_CLIENT_PRINCIPAL = "employees-api-client";

    private final String expectedToken;

    /**
     * Crea el filtro con el token configurado para la aplicación.
     *
     * @param expectedToken token esperado en las solicitudes de la API
     */
    public BearerTokenAuthenticationFilter(String expectedToken) {
        this.expectedToken = expectedToken;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (!isEmployeesApiRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            String providedToken = authorization.substring(BEARER_PREFIX.length());
            if (!tokensMatch(providedToken)) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid bearer token");
                return;
            }
            SecurityContextHolder.getContext().setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(
                            API_CLIENT_PRINCIPAL, null, List.of()));
        }

        filterChain.doFilter(request, response);
    }

    private static boolean isEmployeesApiRequest(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return EMPLOYEES_API_PATH.equals(path) || path.startsWith(EMPLOYEES_API_PATH + "/");
    }

    private boolean tokensMatch(String providedToken) {
        return MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                providedToken.getBytes(StandardCharsets.UTF_8));
    }
}
