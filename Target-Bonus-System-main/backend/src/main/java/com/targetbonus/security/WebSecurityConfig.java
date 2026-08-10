package com.targetbonus.security;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.targetbonus.security.jwt.AuthTokenFilter;
import com.targetbonus.security.services.UserDetailsServiceImpl;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

  @Autowired
  UserDetailsServiceImpl userDetailsService;

  @Autowired
  private AuthEntryPointJwt unauthorizedHandler;

  @Bean
  public AuthTokenFilter authenticationJwtTokenFilter() {
    return new AuthTokenFilter();
  }

  @Bean
  public DaoAuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
    authProvider.setUserDetailsService(userDetailsService);
    authProvider.setPasswordEncoder(passwordEncoder());
    return authProvider;
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
    return authConfig.getAuthenticationManager();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable())
        .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth

            // ── Authentication ───────────────────────────────────────────
            .requestMatchers("/api/auth/signin").permitAll()
            .requestMatchers("/api/auth/signup").hasRole("ADMIN")

            // ── Static frontend assets ────────────────────────────────────
            .requestMatchers(
                org.springframework.http.HttpMethod.GET,
                "/", "/index.html", "/favicon.ico", "/manifest.json",
                "/static/**", "/*.png", "/*.svg")
            .permitAll()
            .requestMatchers(
                "/favicon.ico", "/manifest.json", "/static/**",
                "/public/**", "/css/**", "/js/**", "/images/**")
            .permitAll()

            // ── Public API — no auth required ────────────────────────────
            // This covers ALL /api/public/** including:
            // /api/public/cargo-types/**
            // /api/public/employee-categories
            // /api/public/employees
            // /api/public/rate-files
            // /api/public/pay-offices
            // /api/public/data-entry/** ← new data entry public endpoints
            .requestMatchers("/api/public/**").permitAll()

            // ── Explicit public data-entry rules (belt-and-suspenders) ───
            // Added explicitly in case the wildcard above has any edge case
            // with Spring Security's PathPatternParser in certain versions.
            .requestMatchers("/api/public/data-entry/**").permitAll()
            .requestMatchers("/api/public/labour-payment/**").permitAll()

            // ── Protected API — require valid JWT ────────────────────────
            .requestMatchers("/api/bonus/**").authenticated()
            .requestMatchers("/api/test-labour-payments/**").authenticated()
            .requestMatchers("/api/vessel-entries/**").authenticated()
            .requestMatchers("/api/manpower-entries/**").authenticated()
            .requestMatchers("/api/non-labour-entries/**").authenticated()
            .requestMatchers("/api/employee-categories/**").authenticated()
            .requestMatchers("/api/employees/**").authenticated()
            .requestMatchers("/api/rate-files/**").authenticated()
            .requestMatchers("/api/pay-offices/**").authenticated()
            .requestMatchers("/api/labour-payment/**").authenticated()

            // ── Admin dashboard, inquiries, system settings ──────────────
            .requestMatchers("/api/admin/dashboard/**").hasAnyRole("ADMIN", "PAYMENT_OFFICER")
            .requestMatchers("/api/admin/users/**").hasRole("ADMIN")
            .requestMatchers("/api/inquiries/my").hasRole("DATA_ENTRY")
            .requestMatchers("/api/inquiries/**").authenticated()
            .requestMatchers("/api/system-settings/**").hasAnyRole("ADMIN", "PAYMENT_OFFICER")
            .requestMatchers("/api/bonus-rates/**").hasRole("ADMIN")
            .requestMatchers("/api/users/**").hasRole("ADMIN")
            .requestMatchers("/api/labour-bonus/**").hasAnyRole("ADMIN", "PAYMENT_OFFICER")
            .requestMatchers("/api/non-labour-bonus/**").hasAnyRole("ADMIN", "PAYMENT_OFFICER")

            .anyRequest().authenticated());

    http.authenticationProvider(authenticationProvider());
    http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList(
        "http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:3001", "http://192.168.1.106:3000", "http://10.104.60.237:3000"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList(
        "Authorization", "Content-Type", "Accept", "X-Requested-With", "Origin"));
    configuration.setExposedHeaders(Arrays.asList("Authorization"));
    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}