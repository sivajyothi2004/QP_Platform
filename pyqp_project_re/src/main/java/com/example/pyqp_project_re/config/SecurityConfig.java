package com.example.pyqp_project_re.config;

import com.example.pyqp_project_re.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configure(http))
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // Auth endpoints - Public
                .requestMatchers("/api/auth/**").permitAll()
                
                // All GET requests are public (viewing content)
                .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                
                // Admin endpoints require ADMIN role
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
                // POST, PUT, DELETE require authentication
                .requestMatchers(HttpMethod.POST, "/api/subjects/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/subjects/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/subjects/**").hasRole("ADMIN")
                
                .requestMatchers(HttpMethod.POST, "/api/papers/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/papers/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/papers/**").authenticated()
                
                .requestMatchers(HttpMethod.POST, "/api/notes/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/notes/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/notes/**").authenticated()
                
                .requestMatchers(HttpMethod.POST, "/api/solutions/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/solutions/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/solutions/**").authenticated()
                
                .requestMatchers(HttpMethod.POST, "/api/comments/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/comments/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/comments/**").authenticated()
                
                .requestMatchers(HttpMethod.POST, "/api/likes/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/likes/**").authenticated()
                
                // Error pages
                .requestMatchers("/error").permitAll()
                
                // Favicon
                .requestMatchers("/favicon.ico").permitAll()
                
                // Everything else requires authentication
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}