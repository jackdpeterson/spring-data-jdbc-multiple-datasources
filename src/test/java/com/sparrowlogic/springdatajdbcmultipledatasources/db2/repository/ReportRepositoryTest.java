package com.sparrowlogic.springdatajdbcmultipledatasources.db2.repository;

import com.sparrowlogic.springdatajdbcmultipledatasources.db2.entity.Report;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional("db2TxManager")
class ReportRepositoryTest {

    @Autowired
    private ReportRepository reportRepository;

    @Test
    void shouldPersistAndFetchReport() {
        Report report = new Report();
        report.setReportName("Monthly Report");

        Report saved = reportRepository.save(report);
        assertThat(saved.getId()).isNotNull();

        Report fetched = reportRepository.findById(saved.getId()).orElseThrow();
        assertThat(fetched.getReportName()).isEqualTo("Monthly Report");
    }
}
