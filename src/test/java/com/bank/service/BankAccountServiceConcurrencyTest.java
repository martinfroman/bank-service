package com.bank.service;

import com.bank.dto.CreateBankAccountRequest;
import com.bank.entity.BankAccount;
import com.bank.repository.BankAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BankAccountConcurrencyTest {

    @Autowired
    private BankAccountService service;

    @Autowired
    private BankAccountRepository repository;

    @Test
    void concurrentUpdates_shouldHandleConflicts() throws Exception {
        // Crear cuenta inicial
        BankAccount account = BankAccount.builder()
            .iban("ES111")
            .ownerName("Initial")
            .balance(BigDecimal.valueOf(500.0))
            .type("checking")
            .build();
        repository.save(account);

        UUID accountId = account.getId();

        ExecutorService executor = Executors.newFixedThreadPool(5);

        Callable<Void> task = () -> {
            try {
                String newOwner = "Owner-" + Thread.currentThread().getId();
                CreateBankAccountRequest req = CreateBankAccountRequest.builder()
                    .ownerName(newOwner)
                    .iban("ES111")
                    .balance(BigDecimal.valueOf(500.0))
                    .type("checking")
                    .build();
                service.update(accountId, req);
            } catch (Exception e) {
                System.out.println("Conflict detected: " + e.getClass().getSimpleName());
            }
            return null;
        };

        // Lanzar 10 actualizaciones concurrentes
        var futures = executor.invokeAll(
                java.util.Collections.nCopies(10, task)
        );
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // Leer la cuenta final
        BankAccount updated = repository.findById(accountId).orElseThrow();

        System.out.println("Final ownerName = " + updated.getOwnerName());

        // El nombre final debe ser alguno de los que intentaron setear los hilos
        assertThat(updated.getOwnerName()).startsWith("Owner-");
    }
}

