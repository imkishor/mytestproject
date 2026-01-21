package com.bank.fileupload.config;

import com.bank.fileupload.security.JwtAuthenticationEntryPoint;
import com.bank.fileupload.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security configuration for the file upload API.
 * Configures JWT authentication, authorization, and CORS policies.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityProperties securityProperties;

    @Autowired
    public SecurityConfig(JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                         JwtAuthenticationFilter jwtAuthenticationFilter,
                         SecurityProperties securityProperties) {
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.securityProperties = securityProperties;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(jwtAuthenticationEntryPoint))
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers("/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers(HttpMethod.POST, "/auth/**").permitAll()
                
                // Upload configuration endpoints (authenticated users)
                .requestMatchers(HttpMethod.GET, "/uploads/config/**").authenticated()
                
                // Payment upload endpoints
                .requestMatchers(HttpMethod.POST, "/uploads/payment/*/documents").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/uploads/payment/*/documents").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/uploads/payment/documents/*/download").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/uploads/payment/documents/*").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/uploads/payment/documents/*/status").hasAnyRole("USER", "ADMIN")
                
                // Beneficiary upload endpoints
                .requestMatchers(HttpMethod.POST, "/uploads/beneficiary/*/documents").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/uploads/beneficiary/*/documents").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/uploads/beneficiary/documents/*/download").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/uploads/beneficiary/documents/*").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/uploads/beneficiary/documents/*/status").hasAnyRole("USER", "ADMIN")
                
                // General file management endpoints
                .requestMatchers(HttpMethod.GET, "/uploads/*").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/uploads/*").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/uploads/*/status").hasAnyRole("USER", "ADMIN")
                
                // Audit endpoints (restricted)
                .requestMatchers("/uploads/audit/**").hasAnyRole("ADMIN", "AUDITOR")
                
                // Admin endpoints
                .requestMatchers("/actuator/**").hasRole("ADMIN")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Parse allowed origins from properties
        List<String> allowedOrigins = Arrays.asList(
            securityProperties.getCors().getAllowedOrigins().split(",")
        );
        configuration.setAllowedOriginPatterns(allowedOrigins);
        
        // Parse allowed methods from properties
        List<String> allowedMethods = Arrays.asList(
            securityProperties.getCors().getAllowedMethods().split(",")
        );
        configuration.setAllowedMethods(allowedMethods);
        
        // Parse allowed headers from properties
        List<String> allowedHeaders = Arrays.asList(
            securityProperties.getCors().getAllowedHeaders().split(",")
        );
        configuration.setAllowedHeaders(allowedHeaders);
        
        configuration.setAllowCredentials(securityProperties.getCors().getAllowCredentials());
        configuration.setMaxAge(securityProperties.getCors().getMaxAge());
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // In a real application, this would be replaced with a proper user service
        // that loads users from a database
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin123"))
                .roles("ADMIN", "USER")
                .build();

        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode("user123"))
                .roles("USER")
                .build();

        UserDetails auditor = User.builder()
                .username("auditor")
                .password(passwordEncoder().encode("auditor123"))
                .roles("AUDITOR")
                .build();

        return new InMemoryUserDetailsManager(admin, user, auditor);
    }
}