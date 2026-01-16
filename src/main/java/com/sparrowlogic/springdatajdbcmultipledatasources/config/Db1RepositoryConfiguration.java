package com.sparrowlogic.springdatajdbcmultipledatasources.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;

@Configuration(proxyBeanMethods = false)
@EnableJdbcRepositories(
        basePackages = "com.sparrowlogic.springdatajdbcmultipledatasources.db1.repository",
        jdbcAggregateOperationsRef = "db1NamedParameterJdbcOps",
        transactionManagerRef = "db1TxManager"
)
class Db1RepositoryConfiguration {
}
