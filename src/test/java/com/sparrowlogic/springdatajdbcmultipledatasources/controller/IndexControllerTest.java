package com.sparrowlogic.springdatajdbcmultipledatasources.controller;

import com.sparrowlogic.springdatajdbcmultipledatasources.db1.entity.Account;
import com.sparrowlogic.springdatajdbcmultipledatasources.db2.entity.Report;
import com.sparrowlogic.springdatajdbcmultipledatasources.service.ServiceThatDependsOnTwoDataSources;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IndexController.class)
class IndexControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServiceThatDependsOnTwoDataSources service;

    @Test
    void shouldReturnAccountAndReport() throws Exception {
        Account account = new Account();
        account.setName("test");
        Report report = new Report();
        report.setReportName("test");

        when(service.createdAndFetchBoth())
                .thenReturn(new ServiceThatDependsOnTwoDataSources.AccountAndRecordResponse(account, report));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account.name").value("test"))
                .andExpect(jsonPath("$.report.reportName").value("test"));
    }
}
