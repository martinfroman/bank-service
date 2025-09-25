package com.bank.service;

import com.bank.dto.BankAccountDto;
import com.bank.dto.CreateBankAccountRequest;
import com.bank.entity.BankAccount;
import com.bank.exception.DuplicateResourceException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.BankAccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BankAccountService {

    private final BankAccountRepository repository;
    private final ObjectMapper objectMapper;

    public BankAccountService(BankAccountRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public BankAccountDto create(CreateBankAccountRequest req) {
        repository.findByIban(req.getIban()).ifPresent(a -> {
            throw new DuplicateResourceException("IBAN already exists: " + req.getIban());
        });

        BankAccount ent = BankAccount.builder()
                .iban(req.getIban())
                .ownerName(req.getOwnerName())
                .balance(req.getBalance())
                .type(req.getType())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        BankAccount saved = repository.save(ent);
        return toDto(saved);
    }

    public List<BankAccountDto> list() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public BankAccountDto getById(UUID id) {
        BankAccount a = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        return toDto(a);
    }

    @Transactional
    public BankAccountDto update(UUID id, CreateBankAccountRequest req) {
        BankAccount ent = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        // if IBAN changed, check duplicate
        if (!ent.getIban().equals(req.getIban())) {
            repository.findByIban(req.getIban()).ifPresent(a -> {
                throw new DuplicateResourceException("IBAN already exists: " + req.getIban());
            });
            ent.setIban(req.getIban());
        }
        ent.setOwnerName(req.getOwnerName());
        ent.setBalance(req.getBalance());
        ent.setType(req.getType());
        ent.setUpdatedAt(Instant.now());
        BankAccount saved = repository.save(ent);
        return toDto(saved);
    }

    @Transactional
    public void delete(UUID id) {
        BankAccount ent = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        repository.delete(ent);
    }

    // endpoint that calls itself (GET /api/accounts/{id})
    public BankAccountDto getAndCallSelf(UUID id) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/accounts/" + id))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), BankAccountDto.class);
            } else {
                throw new RuntimeException("Downstream returned " + response.statusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private BankAccountDto toDto(BankAccount ent) {
        BankAccountDto dto = BankAccountDto.builder()
                .id(ent.getId())
                .iban(ent.getIban())
                .ownerName(ent.getOwnerName())
                .balance(ent.getBalance())
                .type(ent.getType())
                .createdAt(ent.getCreatedAt())
                .updatedAt(ent.getUpdatedAt())
                .build();
        return dto;
    }
}
