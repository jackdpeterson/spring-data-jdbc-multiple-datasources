package com.sparrowlogic.springdatajdbcmultipledatasources.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.jdbc.core.convert.DataAccessStrategy;
import org.springframework.data.jdbc.core.convert.JdbcConverter;
import org.springframework.data.relational.core.mapping.RelationalMappingContext;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;

@Configuration(proxyBeanMethods = false)
public class Db1DataSourceConfiguration {

    @Bean("db1DataSourceProperties")
    @ConfigurationProperties("spring.datasource.db1")
    public DataSourceProperties db1DataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("db1DataSource")
    public HikariDataSource db1DataSource(@Qualifier("db1DataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean("db1TxManager")
    public PlatformTransactionManager db1TxManager(@Qualifier("db1DataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean("db1JdbcOps")
    public NamedParameterJdbcOperations db1JdbcOps(@Qualifier("db1DataSource") DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }

    @Bean("db1JdbcTemplate")
    public org.springframework.jdbc.core.JdbcTemplate db1JdbcTemplate(@Qualifier("db1DataSource") DataSource dataSource) {
        return new org.springframework.jdbc.core.JdbcTemplate(dataSource);
    }

    @Bean("db1MappingContext")
    public RelationalMappingContext db1MappingContext() {
        return new org.springframework.data.jdbc.core.mapping.JdbcMappingContext();
    }

    @Bean("db1Converter")
    public JdbcConverter db1Converter(@Qualifier("db1MappingContext") RelationalMappingContext context) {
        return new org.springframework.data.jdbc.core.convert.MappingJdbcConverter(
                context, (identifier, path) -> java.util.Collections.emptyList());
    }

    @Bean("db1Dialect")
    public org.springframework.data.relational.core.dialect.Dialect db1Dialect() {
        return new org.springframework.data.relational.core.dialect.MySqlDialect(
                org.springframework.data.relational.core.sql.IdentifierProcessing.NONE);
    }

    @Bean(defaultCandidate = false)
    @Qualifier("db1DataAccessStrategy")
    public DataAccessStrategy db1DataAccessStrategy(
            @Qualifier("db1MappingContext") RelationalMappingContext context,
            @Qualifier("db1Converter") JdbcConverter converter,
            @Qualifier("db1JdbcOps") NamedParameterJdbcOperations jdbcOperations,
            @Qualifier("db1Dialect") org.springframework.data.relational.core.dialect.Dialect dialect
    ) {
        return new org.springframework.data.jdbc.core.convert.DefaultDataAccessStrategy(
                new org.springframework.data.jdbc.core.convert.SqlGeneratorSource(context, converter, dialect),
                context,
                converter,
                jdbcOperations,
                new org.springframework.data.jdbc.core.convert.SqlParametersFactory(context, converter),
                new org.springframework.data.jdbc.core.convert.InsertStrategyFactory(jdbcOperations, dialect),
                org.springframework.data.jdbc.core.convert.QueryMappingConfiguration.EMPTY
        );
    }

    @Bean("db1NamedParameterJdbcOps")
    public JdbcAggregateOperations db1NamedParameterJdbcOps(
            ApplicationEventPublisher publisher,
            @Qualifier("db1MappingContext") RelationalMappingContext context,
            @Qualifier("db1Converter") JdbcConverter converter,
            @Qualifier("db1DataAccessStrategy") DataAccessStrategy dataAccessStrategy
    ) {
        return new JdbcAggregateTemplate(
                publisher, context,
                converter, dataAccessStrategy
        );
    }
}
