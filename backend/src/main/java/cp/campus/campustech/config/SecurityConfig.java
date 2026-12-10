package cp.campus.campustech.config;

import cp.campus.campustech.security.AppUserDetailsService;
import cp.campus.campustech.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final HandlerExceptionResolver exceptionResolver;
    private final List<String> allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver,
                          @Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.exceptionResolver = exceptionResolver;
        this.allowedOrigins = List.of(allowedOrigins);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Security errors go through GlobalExceptionHandler so 401 and 403 use the common JSON format.
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                exceptionResolver.resolveException(request, response, null, exception))
                        .accessDeniedHandler((request, response, exception) ->
                                exceptionResolver.resolveException(request, response, null, exception)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Users
                        .requestMatchers(HttpMethod.POST, "/api/users").hasRole("ADMIN")
                        // EJERCICIO 2: listar usuarios, solo ADMIN.
                        .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                        // EJERCICIO 6: mi perfil, para cualquier rol. Va antes de /api/users/* (ejercicio 7).
                        .requestMatchers(HttpMethod.GET, "/api/users/me").hasAnyRole("ADMIN", "USER")
                        // EJERCICIO 7: ver un usuario por id, solo ADMIN. Si fuera antes de /me,
                        // un USER recibiría 403 en su propio perfil: el orden importa.
                        .requestMatchers(HttpMethod.GET, "/api/users/*").hasRole("ADMIN")
                        // EJERCICIO 14: cambiar mi contraseña, cualquier rol.
                        .requestMatchers(HttpMethod.PATCH, "/api/users/me/password").hasAnyRole("ADMIN", "USER")
                        // Enrollments (the most specific routes go first)
                        .requestMatchers(HttpMethod.GET, "/api/workshops/*/enrollments").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/workshops/*/enroll").hasRole("USER")
                        .requestMatchers(HttpMethod.DELETE, "/api/workshops/*/enroll").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/enrollments/my").hasRole("USER")
                        // Workshops
                        // EJERCICIO 9: va ANTES de la regla general de GET /api/workshops/*,
                        // porque Spring usa la primera regla que coincide.
                        .requestMatchers(HttpMethod.GET, "/api/workshops/summary").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/workshops", "/api/workshops/*").hasAnyRole("ADMIN", "USER")
                        .requestMatchers(HttpMethod.POST, "/api/workshops").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/workshops/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/workshops/*/status").hasRole("ADMIN")
                        // EJERCICIO 4: eliminar un taller, solo ADMIN. No choca con DELETE /api/workshops/*/enroll,
                        // porque * es un solo tramo de la ruta.
                        .requestMatchers(HttpMethod.DELETE, "/api/workshops/*").hasRole("ADMIN")
                        // Any other route needs a valid token.
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Checks email and password against the database: loads the user and compares the BCrypt hash.
     */
    @Bean
    public AuthenticationProvider authenticationProvider(AppUserDetailsService userDetailsService,
                                                         PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationProvider authenticationProvider) {
        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
