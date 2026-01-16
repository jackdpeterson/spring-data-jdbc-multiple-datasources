package com.sparrowlogic.springdatajdbcmultipledatasources.controller;

import com.sparrowlogic.springdatajdbcmultipledatasources.service.ServiceThatDependsOnTwoDataSources;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IndexController {

    private final ServiceThatDependsOnTwoDataSources serviceThatDependsOnTwoDataSources;

    public IndexController(final ServiceThatDependsOnTwoDataSources serviceThatDependsOnTwoDataSources) {
        this.serviceThatDependsOnTwoDataSources = serviceThatDependsOnTwoDataSources;
    }

    @GetMapping("/")
    public ServiceThatDependsOnTwoDataSources.AccountAndRecordResponse createdAndFetchBoth() {
        return this.serviceThatDependsOnTwoDataSources.createdAndFetchBoth();
    }
}
