package com.hrm.config;

import com.hrm.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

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
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtFilter) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()

                        .requestMatchers("/api/users/**").permitAll()
                        .requestMatchers("/api/roles/**").permitAll()
                        .requestMatchers("/api/payrolls/**").permitAll()
                        .requestMatchers("/api/requitals/**").permitAll()
                        .requestMatchers("/api/allowances/**").permitAll()
                        .requestMatchers("/api/dashboard/**").permitAll()
                        .requestMatchers("/api/performance-reviews/**").permitAll()
                        .requestMatchers("/api/kpi-master/**").permitAll()
                        .requestMatchers("/api/kpi-assignment/**").permitAll()
                        .requestMatchers("/api/kpi-report/**").permitAll()
                        .requestMatchers("/api/organization/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/employees/**").hasAuthority("EMPLOYEE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/employees/**").hasAuthority("EMPLOYEE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/employees/**").hasAuthority("EMPLOYEE_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/employees/**").hasAuthority("EMPLOYEE_DELETE")

                        .requestMatchers(HttpMethod.GET, "/api/departments/**").hasAuthority("DEPARTMENT_READ")
                        .requestMatchers(HttpMethod.POST, "/api/departments/**").hasAuthority("DEPARTMENT_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/departments/**").hasAuthority("DEPARTMENT_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/departments/**").hasAuthority("DEPARTMENT_DELETE")

                        .requestMatchers(HttpMethod.GET, "/api/positions/**").hasAuthority("POSITION_READ")
                        .requestMatchers(HttpMethod.POST, "/api/positions/**").hasAuthority("POSITION_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/positions/**").hasAuthority("POSITION_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/positions/**").hasAuthority("POSITION_DELETE")

                        .requestMatchers(HttpMethod.GET, "/api/contracts/**").hasAuthority("CONTRACT_READ")
                        .requestMatchers(HttpMethod.POST, "/api/contracts/**").hasAuthority("CONTRACT_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/contracts/**").hasAuthority("CONTRACT_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/contracts/**").hasAuthority("CONTRACT_DELETE")

                        .requestMatchers(HttpMethod.GET,"/api/organization/**").hasAuthority("ORGANIZATION_READ")
                        .requestMatchers(HttpMethod.POST,"/api/organization/**").hasAuthority("ORGANIZATION_POST")
                        .requestMatchers(HttpMethod.PUT,"/api/organization/**").hasAuthority("ORGANIZATION_PUT")
                        .requestMatchers(HttpMethod.DELETE,"/api/organization/**").hasAuthority("ORGANIZATION_DELETE")

                        .requestMatchers("/api/stats/**").permitAll()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("https://*.vercel.app","https://*.vn"));
        configuration.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}