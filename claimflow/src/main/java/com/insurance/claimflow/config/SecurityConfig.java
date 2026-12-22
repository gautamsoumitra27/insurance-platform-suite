package com.insurance.claimflow.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean SecurityFilterChain filterChain(HttpSecurity http,@Value("${app.security.enabled:false}") boolean enabled) throws Exception {
  http.csrf(csrf->csrf.disable());
  if(enabled) http.authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/swagger-ui/**","/v3/api-docs/**").permitAll().anyRequest().authenticated()).oauth2ResourceServer(o->o.jwt(Customizer.withDefaults()));
  else http.authorizeHttpRequests(a->a.anyRequest().permitAll());
  return http.build();
 }
}