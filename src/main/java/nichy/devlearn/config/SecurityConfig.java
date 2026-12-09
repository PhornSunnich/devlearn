package nichy.devlearn.config;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        // Public & static resources
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/error").permitAll()

                        // Swagger UI
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").authenticated()

                        // Admin-only Activity Logs
                        .requestMatchers("/activity-logs/**", "/api/activity-logs/**").hasRole("ADMIN")

                        // GET (View) for ADMIN, USER, STUDENT
                        .requestMatchers(HttpMethod.GET, "/", "/dashboard", "/courses", "/categories", "/students", "/enrollments")
                        .hasAnyRole("ADMIN", "USER", "STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasAnyRole("ADMIN", "USER", "STUDENT")

                        // Admin-only edit pages
                        .requestMatchers(HttpMethod.GET, "/**/edit")
                        .hasRole("ADMIN")

                        // Create / Update / Delete (Web & REST API) strictly for ROLE_ADMIN
                        .requestMatchers(HttpMethod.POST, "/courses/**", "/categories/**", "/students/**", "/enrollments/**",
                                "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/courses/**", "/categories/**", "/students/**", "/enrollments/**",
                                "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}