package dev.gearhub.auth;

import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.*;

@Configuration
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  SecurityFilterChain filter(
      HttpSecurity http, BearerFilter bearer, OAuthSuccess oauth, Environment environment)
      throws Exception {
    var csrf = CookieCsrfTokenRepository.withHttpOnlyFalse();
    csrf.setCookiePath("/");
    http.csrf(
        c ->
            c.csrfTokenRepository(csrf)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                .requireCsrfProtectionMatcher(
                    r ->
                        !java.util.Set.of("GET", "HEAD", "OPTIONS").contains(r.getMethod())
                            && r.getServletPath().startsWith("/api/v1/auth/")));
    http.authorizeHttpRequests(
        a ->
            a.requestMatchers(
                    "/api/v1/auth/csrf",
                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/api/v1/auth/verify",
                    "/api/v1/auth/forgot-password",
                    "/api/v1/auth/reset-password",
                    "/api/v1/auth/refresh",
                    "/api/v1/auth/mfa/challenge",
                    "/api/v1/auth/oauth/exchange",
                    "/oauth2/**",
                    "/login/oauth2/**",
                    "/actuator/health",
                    "/error",
                    "/api/v1/payments/vnpay/ipn",
                    "/openapi.json")
                .permitAll()
                .requestMatchers(
                    org.springframework.http.HttpMethod.GET,
                    "/api/v1/products/**",
                    "/api/v1/search",
                    "/api/v1/uploads/**")
                .permitAll()
                .requestMatchers("/api/v1/auth/**")
                .authenticated()
                .requestMatchers("/api/v1/admin/**")
                .hasRole("ADMIN")
                .requestMatchers("/api/v1/staff/**")
                .hasAnyRole("STAFF", "ADMIN")
                .anyRequest()
                .hasAnyRole("CUSTOMER", "STAFF", "ADMIN"));
    http.addFilterBefore(bearer, UsernamePasswordAuthenticationFilter.class);
    http.exceptionHandling(
        e ->
            e.authenticationEntryPoint((req, res, ex) -> res.sendError(401))
                .accessDeniedHandler((req, res, ex) -> res.sendError(403)));
    http.sessionManagement(
        s ->
            s.sessionCreationPolicy(
                org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED));
    if (environment.matchesProfiles("google"))
      http.oauth2Login(
          o ->
              o.successHandler(oauth)
                  .failureHandler((req, res, ex) -> res.sendRedirect("/login?error=oauth")));
    return http.build();
  }

  @Bean
  org.springframework.boot.web.servlet.FilterRegistrationBean<BearerFilter> bearerRegistration(
      BearerFilter filter) {
    var registration = new org.springframework.boot.web.servlet.FilterRegistrationBean<>(filter);
    registration.setEnabled(false);
    return registration;
  }
}
