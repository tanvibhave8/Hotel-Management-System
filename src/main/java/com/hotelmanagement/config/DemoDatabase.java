package com.hotelmanagement.config;

import java.sql.Connection;
import javax.sql.DataSource;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

@Configuration
class DemoDatabase {
    @Bean
    ApplicationRunner seedDemo(DataSource dataSource) {
        return args -> {
            try (Connection connection = dataSource.getConnection()) {
                if (!connection.getMetaData().getURL().startsWith("jdbc:h2:")) {
                    return;
                }
                ScriptUtils.executeSqlScript(connection, new ClassPathResource("hotel-schema.sql"));
                try (var statement = connection.createStatement();
                     var marker = statement.executeQuery("SELECT version FROM DemoSeed WHERE version = 1")) {
                    if (marker.next()) {
                        return;
                    }
                }
                connection.setAutoCommit(false);
                try {
                    ScriptUtils.executeSqlScript(connection, new ClassPathResource("hotel-seed.sql"));
                    connection.commit();
                } catch (RuntimeException | java.sql.SQLException error) {
                    connection.rollback();
                    throw error;
                }
            }
        };
    }
}
