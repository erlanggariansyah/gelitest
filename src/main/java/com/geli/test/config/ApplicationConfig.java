package com.geli.test.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;

@Configuration
@ComponentScan(basePackages = {
        "com.geli.test.application.usecase",
        "com.geli.test.domain.service"
})
public class ApplicationConfig {
}
