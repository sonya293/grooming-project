package org.example.grooming.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // пароли хранятся в БД только в виде BCrypt-хеша
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // для /api/** CSRF отключён: туда ходит наш RestClient без формы
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))

                .authorizeHttpRequests(auth -> auth
                        // открыто всем
                        .requestMatchers("/", "/catalog", "/reviews", "/login", "/register",
                                "/access-denied", "/error", "/style.css").permitAll()
                        .requestMatchers("/api/**", "/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**").permitAll()

                        // только администратор
                        .requestMatchers("/admin/users/**").hasRole("ADMIN")

                        // администратор и менеджер
                        .requestMatchers("/admin/**", "/reviews/delete/**")
                        .hasAnyRole("ADMIN", "MANAGER")

                        // всё остальное (/my/**, /appointment/**, /reviews/add) - любой вошедший
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

        return http.build();
    }
}
