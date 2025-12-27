package com.kinetic.filesprocessorkinetic.config.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

/**
 * MySQL Database Configuration - TEMPLATE
 * 
 * <p>This is a ready-to-use template for MySQL support.
 * Demonstrates how easy it is to add another database.
 * 
 * <h3>To Activate MySQL</h3>
 * <pre>
 * 1. Add dependency to build.gradle:
 *    runtimeOnly 'com.mysql:mysql-connector-j'
 * 
 * 2. Create application-mysql.yml:
 *    spring:
 *      datasource:
 *        url: jdbc:mysql://localhost:3306/filesprocessor
 *        username: root
 *        password: your_password
 * 
 * 3. Run with mysql profile:
 *    ./gradlew bootRun --args='--spring.profiles.active=mysql'
 * </pre>
 * 
 * <p>Notice: This class is almost identical to PostgreSQLDatabaseConfig.
 * Only the JDBC URL, driver class, and dialect changed. That's the benefit
 * of good design patterns!
 */
@Configuration
@Profile("mysql")
public class MySQLDatabaseConfig extends DatabaseConfig {
    
    @Value("${spring.datasource.url:jdbc:mysql://localhost:3306/filesprocessor}")
    private String url;
    
    @Value("${spring.datasource.username:root}")
    private String username;
    
    @Value("${spring.datasource.password:}")
    private String password;
    
    @Bean
    @Primary
    public DataSource dataSource() {
        return createDataSource();
    }
    
    @Override
    protected DataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setPoolName("MySQL-HikariPool");
        
        return new HikariDataSource(config);
    }
    
    @Override
    protected String getDialect() {
        return "org.hibernate.dialect.MySQLDialect";
    }
}
