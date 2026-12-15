package com.one.mx.empleados.security;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.StringUtils;

/**
 * Configura la autenticación Bearer y las rutas públicas de la aplicación.
 *
 * @author ISC Elson Jair Castillo R.
 * @implNote Tipo de clase: configuración de seguridad.
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "API token")
public class SecurityConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecurityConfiguration.class);
    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final String apiToken;

    /**
     * Inicializa la configuración con un token externo o genera uno temporal para desarrollo.
     *
     * @param configuredApiToken token compartido configurado fuera del código fuente; puede estar vacío
     */
    public SecurityConfiguration(@Value("${app.security.api-token:}") String configuredApiToken) {
        if (StringUtils.hasText(configuredApiToken)) {
            this.apiToken = configuredApiToken;
        } else {
            this.apiToken = generateApiToken();
            LOGGER.warn(
                    "EMPLOYEES_API_TOKEN no está configurado. Token temporal generado para esta ejecución: {}",
                    this.apiToken);
        }
    }

    /**
     * Protege los endpoints de empleados y mantiene disponibles la consola H2 y la documentación.
     *
     * @param http configuración HTTP de Spring Security
     * @return cadena de filtros de seguridad
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/employees", "/employees/**", "/h2-console/**"))
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/employees", "/employees/**").authenticated()
                        .anyRequest().permitAll())
                .addFilterBefore(
                        new BearerTokenAuthenticationFilter(apiToken),
                        UsernamePasswordAuthenticationFilter.class)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable);
        try {
            return http.build();
        } catch (Exception exception) {
            throw new IllegalStateException("No se pudo configurar la seguridad HTTP", exception);
        }
    }

    private static String generateApiToken() {
        byte[] tokenBytes = new byte[TOKEN_BYTE_LENGTH];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }
}
