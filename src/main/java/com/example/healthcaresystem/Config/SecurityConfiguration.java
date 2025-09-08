package com.example.healthcaresystem.Config;


import com.example.healthcaresystem.JWT.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import static com.example.healthcaresystem.Roles.Permission.*;
import static com.example.healthcaresystem.Roles.Role.*;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfiguration {

    // Public endpoints - no authentication required
    private static final String[] WHITE_LIST_URL = {
            "/api/v1/auth/**",
            "/api/v1/public/**",
            "/v2/api-docs",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/swagger-ui/**",
            "/webjars/**",
            "/swagger-ui.html"
    };

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;
    private final LogoutHandler logoutHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //we need t diable csrf since we are using jwt and it is taking care of the security
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(req ->
                        req.requestMatchers(WHITE_LIST_URL)
                                .permitAll()

                                // Admin endpoints - full access
                                .requestMatchers("/api/v1/admin/**").hasRole(ADMIN.name())
                                .requestMatchers(GET, "/api/v1/admin/**").hasAuthority(DOCTOR_READ.name())
                                .requestMatchers(POST, "/api/v1/admin/**").hasAuthority(DOCTOR_CREATE.name())
                                .requestMatchers(PUT, "/api/v1/admin/**").hasAuthority(DOCTOR_UPDATE.name())
                                .requestMatchers(DELETE, "/api/v1/admin/**").hasAuthority(DOCTOR_DELETE.name())

                                // Doctor endpoints - doctors can manage patients and appointments
                                .requestMatchers("/api/v1/doctor/**").hasAnyRole(ADMIN.name(), DOCTOR.name())
                                .requestMatchers(GET, "/api/v1/doctor/**").hasAnyAuthority(PATIENT_READ.name(), APPOINTMENT_READ.name())
                                .requestMatchers(POST, "/api/v1/doctor/**").hasAnyAuthority(PRESCRIPTION_CREATE.name(), MEDICAL_RECORD_CREATE.name())
                                .requestMatchers(PUT, "/api/v1/doctor/**").hasAnyAuthority(APPOINTMENT_UPDATE.name(), MEDICAL_RECORD_UPDATE.name())

                                // Patient endpoints - patients can view their own data and book appointments
                                .requestMatchers(GET, "/api/v1/patient/my-records").hasRole(PATIENT.name())
                                .requestMatchers(POST, "/api/v1/patient/book-appointment").hasRole(PATIENT.name())
                                .requestMatchers(GET, "/api/v1/patient/my-appointments").hasRole(PATIENT.name())

                                // Public doctor search - anyone can search doctors
                                .requestMatchers(GET, "/api/v1/public/doctors/search").permitAll()
                                .requestMatchers(GET, "/api/v1/public/doctors/*/available-slots").permitAll()

                                .anyRequest()
                                .authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .logout(logout ->
                        logout.logoutUrl("/api/v1/auth/logout")
                                .addLogoutHandler(logoutHandler)
                                .logoutSuccessHandler((request, response, authentication) -> SecurityContextHolder.clearContext())
                );

        return http.build();
    }
}