package com.sparrowlogic.springdatajdbcmultipledatasources;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    private static final MySQLContainer db1Container = new MySQLContainer(DockerImageName.parse("mysql:latest"))
            .withDatabaseName("first");

    private static final MySQLContainer db2Container = new MySQLContainer(DockerImageName.parse("mysql:latest"))
            .withDatabaseName("second");

    static {
        db1Container.start();
        db2Container.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.db1.url", db1Container::getJdbcUrl);
        registry.add("spring.datasource.db1.username", db1Container::getUsername);
        registry.add("spring.datasource.db1.password", db1Container::getPassword);

        registry.add("spring.datasource.db2.url", db2Container::getJdbcUrl);
        registry.add("spring.datasource.db2.username", db2Container::getUsername);
        registry.add("spring.datasource.db2.password", db2Container::getPassword);
    }
}
