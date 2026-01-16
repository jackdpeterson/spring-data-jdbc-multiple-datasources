package com.sparrowlogic.springdatajdbcmultipledatasources.service;

import com.sparrowlogic.springdatajdbcmultipledatasources.db1.entity.Account;
import com.sparrowlogic.springdatajdbcmultipledatasources.db1.repository.AccountRepository;
import com.sparrowlogic.springdatajdbcmultipledatasources.db2.entity.Report;
import com.sparrowlogic.springdatajdbcmultipledatasources.db2.repository.ReportRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ServiceThatDependsOnTwoDataSources {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceThatDependsOnTwoDataSources.class);

    private final AccountRepository accountRepository;

    private final ReportRepository reportRepository;

    public ServiceThatDependsOnTwoDataSources(
            final AccountRepository accountRepository,
            final ReportRepository reportRepository
    ) {
        this.accountRepository = accountRepository;
        this.reportRepository = reportRepository;
    }


    public AccountAndRecordResponse createdAndFetchBoth() {
        Account account = new Account();
        account.setName("test");
        LOGGER.info("Saving account: {}", account);
        accountRepository.save(account);
        LOGGER.info("Saved account: {}", account);


        Report report = new Report();
        report.setReportName("test");
        LOGGER.info("Saving report: {}", report);
        reportRepository.save(report);
        LOGGER.info("Saved report: {}", report);

        return new AccountAndRecordResponse(account, report);
    }

    public record AccountAndRecordResponse(Account account, Report report) {
    }

}
