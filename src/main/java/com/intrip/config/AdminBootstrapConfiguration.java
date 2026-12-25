package com.intrip.config;

import com.intrip.user.service.AdminBootstrapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class AdminBootstrapConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "app.admin-bootstrap",name = "enabled",havingValue = "false")
    CommandLineRunner createInitialAdmin(AdminBootstrapService adminBootstrapService,
                                         @Value("${app.admin-bootstrap.email:}")String email,
                                         @Value("${app.admin-bootstrap.password:}")String password,
                                         @Value("${app.admin-bootstrap.full-name:Intrip Admin}")String fullName
    ){
        return args -> adminBootstrapService.createInitialAdmin(email,password,fullName);

    }
}
