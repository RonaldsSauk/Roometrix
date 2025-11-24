package be.kdg.programming3.int3t15.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())   // Disable CSRF for now
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()   // Allow all URLs
                )
                .formLogin(login -> login.disable()) // Disable Spring Security login
                .logout(logout -> logout.disable()); // Disable logout too

        return http.build();
    }
}
