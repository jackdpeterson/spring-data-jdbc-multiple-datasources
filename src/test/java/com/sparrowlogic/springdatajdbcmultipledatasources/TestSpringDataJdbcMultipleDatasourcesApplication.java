package com.sparrowlogic.springdatajdbcmultipledatasources;

import org.springframework.boot.SpringApplication;

public class TestSpringDataJdbcMultipleDatasourcesApplication {

    public static void main(String[] args) {
        SpringApplication.from(SpringDataJdbcMultipleDatasourcesApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }

}
