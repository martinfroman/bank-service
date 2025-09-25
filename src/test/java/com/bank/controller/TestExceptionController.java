package com.bank.controller;

import com.bank.exception.DuplicateResourceException;
import com.bank.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestExceptionController {

    @GetMapping("/duplicate")
    public void duplicate() {
        throw new DuplicateResourceException("Duplicate resource!");
    }

    @GetMapping("/notfound")
    public void notFound() {
        throw new ResourceNotFoundException("Resource not found!");
    }

    @GetMapping("/generic")
    public void generic() throws Exception {
        throw new Exception("Generic error!");
    }
}
