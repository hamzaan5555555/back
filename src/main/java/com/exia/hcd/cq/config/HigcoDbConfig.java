package com.exia.hcd.cq.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
        basePackages = "com.exia.hcd.higco.repository",
        entityManagerFactoryRef = "higcoEntityManagerFactory",
        transactionManagerRef = "higcoTransactionManager"
)
public class HigcoDbConfig {

    @Bean(name = "higcoDataSource")
    @ConfigurationProperties(prefix = "higco.datasource")
    public HikariDataSource higcoDataSource() {
        return new HikariDataSource();
    }

    @Bean(name = "higcoEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean higcoEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("higcoDataSource") DataSource dataSource) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

        return builder
                .dataSource(dataSource)
                .packages("com.exia.hcd.higco.entity")
                .persistenceUnit("higco")
                .properties(properties)
                .build();
    }

    @Bean(name = "higcoTransactionManager")
    public PlatformTransactionManager higcoTransactionManager(
            @Qualifier("higcoEntityManagerFactory") LocalContainerEntityManagerFactoryBean factory) {
        return new JpaTransactionManager(factory.getObject());
    }
}