package com.sparrowlogic.springdatajdbcmultipledatasources.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;

@Configuration
public class Db1MigrationConfiguration {

    @Bean(initMethod = "migrate")
    public Flyway firstFlyway(@Qualifier("db1DataSource") DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/db1")
                .baselineOnMigrate(true)
                .load();
    }
}
