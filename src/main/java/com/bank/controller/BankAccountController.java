package com.bank.controller;

import com.bank.dto.BankAccountDto;
import com.bank.dto.CreateBankAccountRequest;
import com.bank.service.BankAccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class BankAccountController {

    private final BankAccountService service;

    public BankAccountController(BankAccountService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BankAccountDto> create(@Valid @RequestBody CreateBankAccountRequest req) {
        BankAccountDto dto = service.create(req);
        URI location = URI.create("/api/accounts/" + dto.getId());
        return ResponseEntity.created(location).body(dto);
    }

    @GetMapping
    public List<BankAccountDto> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public BankAccountDto getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public BankAccountDto update(@PathVariable UUID id, @Valid @RequestBody CreateBankAccountRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/selfcall")
    public BankAccountDto selfcall(@PathVariable UUID id) {
        return service.getAndCallSelf(id);
    }

}
