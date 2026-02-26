package ceb.model;

import ceb.service.Sha512PasswordEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Phân quyền cho các URL
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/about", "/contact", "/auth/register",
                                 "/css/**", "/js/**", "/img/**" , "/webfonts/**").permitAll()
                .requestMatchers("/admin/**").hasAuthority("Admin")   // chỉ Admin mới vào được
                .anyRequest().authenticated()
            )

            // Cấu hình form login
            .formLogin(login -> login
            .loginPage("/auth/login")
            .loginProcessingUrl("/auth/login")
            .successHandler((request, response, authentication) -> {
                if (!response.isCommitted()) {
                    boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("Admin"));
                    response.sendRedirect(isAdmin ? "/admin/categories" : "/auth/index");
                }
            })

            .permitAll()
        )

            // Cấu hình logout
            .logout(logout -> logout
                .logoutUrl("/auth/logout")
                .logoutSuccessUrl("/")
                .permitAll()
            )

            // Cấu hình OAuth2 login (Google, Facebook...)
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/auth/login")
                .defaultSuccessUrl("/auth/index", true)
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new Sha512PasswordEncoder();
    }
}
