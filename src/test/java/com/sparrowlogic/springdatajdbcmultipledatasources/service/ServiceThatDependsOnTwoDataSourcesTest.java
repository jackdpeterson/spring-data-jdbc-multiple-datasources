package com.sparrowlogic.springdatajdbcmultipledatasources.service;

import com.sparrowlogic.springdatajdbcmultipledatasources.db1.entity.Account;
import com.sparrowlogic.springdatajdbcmultipledatasources.db1.repository.AccountRepository;
import com.sparrowlogic.springdatajdbcmultipledatasources.db2.entity.Report;
import com.sparrowlogic.springdatajdbcmultipledatasources.db2.repository.ReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceThatDependsOnTwoDataSourcesTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private ServiceThatDependsOnTwoDataSources service;

    @Test
    void shouldCreateAndFetchBoth() {
        Account account = new Account();
        account.setName("test");
        Report report = new Report();
        report.setReportName("test");

        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(reportRepository.save(any(Report.class))).thenReturn(report);

        ServiceThatDependsOnTwoDataSources.AccountAndRecordResponse response = service.createdAndFetchBoth();

        assertThat(response.account()).isNotNull();
        assertThat(response.report()).isNotNull();
        verify(accountRepository).save(any(Account.class));
        verify(reportRepository).save(any(Report.class));
    }
}
