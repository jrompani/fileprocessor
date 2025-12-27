package com.kinetic.filesprocessorkinetic.config.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

/**
 * H2 Database Configuration - Default Profile
 * 
 * <p>This configuration is active by default (no profile specified).
 * H2 is an in-memory database perfect for development and testing.
 * 
 * <h3>When to Use</h3>
 * <ul>
 *   <li>Local development</li>
 *   <li>Unit and integration tests</li>
 *   <li>Quick prototyping</li>
 *   <li>CI/CD pipelines (fast, no external dependencies)</li>
 * </ul>
 * 
 * <h3>Characteristics</h3>
 * <ul>
 *   <li><b>Type</b>: In-memory (data lost on restart)</li>
 *   <li><b>Speed</b>: Very fast</li>
 *   <li><b>Setup</b>: Zero configuration</li>
 *   <li><b>Console</b>: Available at /h2-console</li>
 * </ul>
 * 
 * <h3>Activation</h3>
 * <pre>
 * # Active by default
 * ./gradlew bootRun
 * 
 * # Or explicitly
 * ./gradlew bootRun --args='--spring.profiles.active=h2'
 * </pre>
 */
@Configuration
@Profile({"default", "h2", "dev", "test"})
public class H2DatabaseConfig extends DatabaseConfig {
    
    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.hikari")
    public DataSource dataSource() {
        return createDataSource();
    }
    
    @Override
    protected DataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:testdb");
        config.setDriverClassName("org.h2.Driver");
        config.setUsername("sa");
        config.setPassword("");
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setPoolName("H2-HikariPool");
        
        return new HikariDataSource(config);
    }
    
    @Override
    protected String getDialect() {
        return "org.hibernate.dialect.H2Dialect";
    }
    
    @Override
    protected boolean shouldShowSQL() {
        return true; // Show SQL in development
    }
}
