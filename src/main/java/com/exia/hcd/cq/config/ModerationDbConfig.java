package com.exia.hcd.cq.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = {
                "com.exia.hcd.moderation.repository",
                "com.exia.hcd.cq.repository"
        },
        entityManagerFactoryRef = "moderationEntityManagerFactory",
        transactionManagerRef = "moderationTransactionManager"
)
public class ModerationDbConfig {

    @Bean(name = "moderationDataSource")
    @Primary
    @ConfigurationProperties(prefix = "moderation.datasource")
    public HikariDataSource moderationDataSource() {
        return new HikariDataSource();
    }

    @Bean(name = "moderationEntityManagerFactory")
    @Primary
    public LocalContainerEntityManagerFactoryBean moderationEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("moderationDataSource") DataSource dataSource) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

        return builder
                .dataSource(dataSource)
                // 👇 ها هو السطر لي تصلح باش يقراهم بجوج 👇
                .packages("com.exia.hcd.moderation.entity", "com.exia.hcd.cq.entity")
                .persistenceUnit("moderation")
                .properties(properties)
                .build();
    }

    @Bean(name = "moderationTransactionManager")
    @Primary
    public PlatformTransactionManager moderationTransactionManager(
            @Qualifier("moderationEntityManagerFactory") LocalContainerEntityManagerFactoryBean factory) {
        return new JpaTransactionManager(factory.getObject());
    }
}