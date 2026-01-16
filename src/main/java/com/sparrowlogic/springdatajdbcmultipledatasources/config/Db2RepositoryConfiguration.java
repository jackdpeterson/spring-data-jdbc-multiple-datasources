package com.sparrowlogic.springdatajdbcmultipledatasources.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;

@Configuration(proxyBeanMethods = false)
@EnableJdbcRepositories(
        basePackages = "com.sparrowlogic.springdatajdbcmultipledatasources.db2.repository",
        jdbcAggregateOperationsRef = "db2NamedParameterJdbcOps",
        transactionManagerRef = "db2TxManager"
)
class Db2RepositoryConfiguration {
}
