package com.bank.repository;

import com.bank.entity.BankAccount;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BankAccountRepositoryTest {

    @Autowired
    private BankAccountRepository repository;

    @Test
    void saveAndFindById_shouldWork() {
        // Crear cuenta
        BankAccount account = BankAccount.builder()
                .ownerName("Juan")
                .iban("ES123")
                .balance(BigDecimal.valueOf(1000))
                .type("checking")
                .build();

        repository.save(account);

        // Buscar por ID
        Optional<BankAccount> found = repository.findById(account.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getOwnerName()).isEqualTo("Juan");
        assertThat(found.get().getIban()).isEqualTo("ES123");
    }

    @Test
    void findByIban_shouldReturnAccount() {
        // Crear cuenta
        BankAccount account = BankAccount.builder()
                .ownerName("Laura")
                .iban("ES456")
                .balance(BigDecimal.valueOf(500.0))
                .type("checking")
                .build();

        repository.save(account);

        // Buscar por IBAN
        Optional<BankAccount> found = repository.findByIban("ES456");
        assertThat(found).isPresent();
        assertThat(found.get().getOwnerName()).isEqualTo("Laura");
        assertThat(found.get().getBalance()).isEqualTo(BigDecimal.valueOf(500.0));
    }

    @Test
    void findByIban_nonExisting_shouldReturnEmpty() {
        Optional<BankAccount> found = repository.findByIban("NONEXISTENT");
        assertThat(found).isEmpty();
    }
}
