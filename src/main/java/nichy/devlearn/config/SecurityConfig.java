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
                        // Swagger UI (អាចដាក់ authenticated ឬ hasRole('ADMIN') តាមតម្រូវការ)
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").authenticated()

                        // GET (View) សម្រាប់ទាំង ADMIN, USER, STUDENT ដែលបាន Login
                        .requestMatchers(HttpMethod.GET, "/", "/dashboard", "/courses", "/categories", "/students", "/enrollments")
                        .hasAnyRole("ADMIN", "USER", "STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasAnyRole("ADMIN", "USER", "STUDENT")

                        // Create / Update / Delete (Web & REST API) ផ្តាច់មុខសម្រាប់ ROLE_ADMIN
                        .requestMatchers(HttpMethod.POST, "/courses/**", "/categories/**", "/students/**", "/enrollments/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/courses/**", "/api/categories/**", "/api/students/**", "/api/enrollments/**")
                        .hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}