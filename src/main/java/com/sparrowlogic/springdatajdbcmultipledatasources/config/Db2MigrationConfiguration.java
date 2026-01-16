package com.sparrowlogic.springdatajdbcmultipledatasources.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;

@Configuration
public class Db2MigrationConfiguration {

    @Bean(initMethod = "migrate")
    public Flyway secondFlyway(@Qualifier("db2DataSource") DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/db2")
                .baselineOnMigrate(true)
                .load();
    }
}
