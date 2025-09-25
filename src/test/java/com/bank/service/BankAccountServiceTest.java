package com.bank.service;

import com.bank.dto.BankAccountDto;
import com.bank.dto.CreateBankAccountRequest;
import com.bank.entity.BankAccount;
import com.bank.exception.DuplicateResourceException;
import com.bank.repository.BankAccountRepository;
import com.bank.exception.ResourceNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BankAccountServiceTest {

    private BankAccountRepository repository;
    private ObjectMapper objectMapper;
    private BankAccountService service;

    private BankAccount existingAccount;
    private UUID existingId;

    @BeforeEach
    void setUp() {
        repository = mock(BankAccountRepository.class);
        objectMapper = new ObjectMapper();
        service = new BankAccountService(repository, objectMapper);

        existingId = UUID.randomUUID();
        existingAccount = BankAccount.builder()
                .id(existingId)
                .ownerName("Juan")
                .iban("ES111")
                .balance(BigDecimal.valueOf(1000.0))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void create_shouldSaveAndReturnDto() {
        CreateBankAccountRequest req = CreateBankAccountRequest.builder()
                .ownerName("Laura")
                .iban("ES222")
                .balance(BigDecimal.valueOf(500.0))
                .type("checking")
                .build();

        BankAccount account = BankAccount.builder()
                .id(UUID.randomUUID())
                .ownerName("Laura")
                .iban("ES222")
                .balance(BigDecimal.valueOf(500.0))
                .type("checking")
                .build();

        when(repository.findByIban("ES222")).thenReturn(Optional.empty());
//        when(repository.save(any(BankAccount.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repository.save(any(BankAccount.class))).thenReturn(account);

        BankAccountDto dto = service.create(req);

        assertNotNull(dto.getId());
        assertEquals("Laura", dto.getOwnerName());
        assertEquals("ES222", dto.getIban());
        assertEquals(BigDecimal.valueOf(500.0), dto.getBalance());

        verify(repository).save(any(BankAccount.class));
    }

    @Test
    void create_duplicateIban_shouldThrow() {
        CreateBankAccountRequest req = CreateBankAccountRequest.builder()
                .ownerName("Laura")
                .iban("ES111")
                .balance(BigDecimal.valueOf(500.0))
                .build();

        when(repository.findByIban("ES111")).thenReturn(Optional.of(existingAccount));

        assertThrows(DuplicateResourceException.class, () -> service.create(req));
    }

    @Test
    void getById_existing_shouldReturnDto() {
        when(repository.findById(existingId)).thenReturn(Optional.of(existingAccount));

        BankAccountDto dto = service.getById(existingId);

        assertEquals("Juan", dto.getOwnerName());
        assertEquals("ES111", dto.getIban());
    }

    @Test
    void getById_nonExisting_shouldThrow() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(id));
    }

    @Test
    void update_shouldModifyAndReturnDto() {
        CreateBankAccountRequest req = CreateBankAccountRequest.builder()
                .ownerName("Pedro")
                .iban("ES111") // same IBAN
                .balance(BigDecimal.valueOf(1500.0))
                .build();

        when(repository.findById(existingId)).thenReturn(Optional.of(existingAccount));
        when(repository.save(any(BankAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        BankAccountDto updated = service.update(existingId, req);

        assertEquals("Pedro", updated.getOwnerName());
        assertEquals(BigDecimal.valueOf(1500.0), updated.getBalance());
    }

    @Test
    void update_changeIban_duplicate_shouldThrow() {
        CreateBankAccountRequest req = CreateBankAccountRequest.builder()
                .ownerName("Pedro")
                .iban("ES999") // new IBAN
                .balance(BigDecimal.valueOf(1500.0))
                .build();

        BankAccount other = BankAccount.builder()
                .id(UUID.randomUUID())
                .iban("ES999")
                .ownerName("Someone")
                .balance(BigDecimal.valueOf(0.0))
                .build();

        when(repository.findById(existingId)).thenReturn(Optional.of(existingAccount));
        when(repository.findByIban("ES999")).thenReturn(Optional.of(other));

        assertThrows(DuplicateResourceException.class, () -> service.update(existingId, req));
    }

    @Test
    void delete_existing_shouldCallRepository() {
        when(repository.findById(existingId)).thenReturn(Optional.of(existingAccount));

        service.delete(existingId);

        verify(repository).delete(existingAccount);
    }

    @Test
    void delete_nonExisting_shouldThrow() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.delete(id));
    }

    @Test
    void list_shouldReturnAllAccounts() {
        when(repository.findAll()).thenReturn(List.of(existingAccount));

        List<BankAccountDto> all = service.list();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).getOwnerName()).isEqualTo("Juan");
    }
}
