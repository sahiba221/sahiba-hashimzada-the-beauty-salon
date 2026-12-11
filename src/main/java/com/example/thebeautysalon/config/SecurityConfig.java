package com.example.thebeautysalon.config;

import com.example.thebeautysalon.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()

                        // 2. Categories & Beauty Services (Yalnız ADMIN yarada, dəyişə və silə bilər)
                        .requestMatchers(HttpMethod.POST, "/api/categories/**", "/api/beauty-services/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categories/**", "/api/beauty-services/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**", "/api/beauty-services/**").hasRole("ADMIN")

                        // 3. Masters (Yaratmaq və silmək ADMIN, yeniləmək ADMIN və MASTER)
                        .requestMatchers(HttpMethod.POST, "/api/masters/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/masters/**").hasAnyRole("ADMIN", "MASTER")
                        .requestMatchers(HttpMethod.DELETE, "/api/masters/**").hasRole("ADMIN")

                        // 4. Work Schedules (ADMIN və MASTER idarə edir)
                        .requestMatchers(HttpMethod.POST, "/api/work-schedules/**").hasAnyRole("ADMIN", "MASTER")
                        .requestMatchers(HttpMethod.PUT, "/api/work-schedules/**").hasAnyRole("ADMIN", "MASTER")
                        .requestMatchers(HttpMethod.DELETE, "/api/work-schedules/**").hasAnyRole("ADMIN", "MASTER")

                        // 5. Bookings (Yaratmaq CLIENT/ADMIN, silmək ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/bookings/**").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/bookings/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/bookings/*/complete").hasAnyRole("ADMIN", "MASTER")

                        // 6. Reviews (Yaratmaq/yeniləmək CLIENT, silmək CLIENT və ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/reviews/**").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.PUT, "/api/reviews/**").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.DELETE, "/api/reviews/**").hasAnyRole("CLIENT", "ADMIN")

                        // 7. Users (Ümumi siyahını görmək və silmək ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/users/**").hasRole("ADMIN")



                        // Qalan bütün GET və digər sorğular üçün sadəcə login (token) kifayətdir
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}