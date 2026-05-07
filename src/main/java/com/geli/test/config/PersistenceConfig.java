package com.geli.test.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(basePackages = "com.geli.test.adapter.persistence.repository")
@EnableTransactionManagement
public class PersistenceConfig {
}
