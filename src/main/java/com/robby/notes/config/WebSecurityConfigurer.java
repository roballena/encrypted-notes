package com.robby.notes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class WebSecurityConfigurer {

    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        UserDetails user1 = User
            .withUsername("notesuser")
            .password("{noop}secret")
            .roles("USER")
            .build();
        UserDetails user2 = User
            .withUsername("notesuser2")
            .password("{noop}secret")
            .roles("USER")
            .build();
        return new InMemoryUserDetailsManager(user1, user2);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)  // disable CSRF
            .authorizeHttpRequests(auth ->
                auth
                    .requestMatchers("/notes/shared/**").permitAll()
                    .anyRequest().hasRole("USER")
            )
            .httpBasic(Customizer.withDefaults())
            .build();
    }
}