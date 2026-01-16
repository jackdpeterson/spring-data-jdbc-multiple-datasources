package com.sparrowlogic.springdatajdbcmultipledatasources.db2.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("report")
public class Report {

    @Id
    private Long id;

    private String reportName;

    public Long getId() {
        return id;
    }

    public String getReportName() {
        return this.reportName;
    }

    public void setReportName(final String reportName) {
        this.reportName = reportName;
    }
}
