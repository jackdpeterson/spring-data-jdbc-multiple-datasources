package com.sparrowlogic.springdatajdbcmultipledatasources.db1.repository;

import com.sparrowlogic.springdatajdbcmultipledatasources.db1.entity.Account;
import org.springframework.data.repository.ListCrudRepository;

public interface AccountRepository extends ListCrudRepository<Account, Long> {
}
