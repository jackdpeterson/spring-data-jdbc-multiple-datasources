package com.sparrowlogic.springdatajdbcmultipledatasources.db1.repository;

import com.sparrowlogic.springdatajdbcmultipledatasources.db1.entity.Account;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional("db1TxManager")
class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void shouldPersistAndFetchAccount() {
        Account account = new Account();
        account.setName("Test Account");

        Account saved = accountRepository.save(account);
        assertThat(saved.getId()).isNotNull();

        Account fetched = accountRepository.findById(saved.getId()).orElseThrow();
        assertThat(fetched.getName()).isEqualTo("Test Account");
    }
}
