package com.tripsync.config;

import com.tripsync.user.service.AdminBootstrapService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfiguration {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapConfiguration.class);

    @Bean
    @ConditionalOnProperty(prefix = "app.admin-bootstrap", name="enabled", havingValue = "true")
    CommandLineRunner createInitialAdmin(AdminBootstrapService adminBootstrapService,
                                         PasswordEncoder passwordEncoder,
                                         @Value("${app.admin-bootstrap.email}") String email,
                                         @Value("${app.admin-bootstrap.password}") String password,
                                         @Value("${app.admin-bootstrap.full-name:TripSync Admin}") String fullname
                                         ) {
        return args -> adminBootstrapService.createInitialAdmin(email, password, fullname);
        }
}

