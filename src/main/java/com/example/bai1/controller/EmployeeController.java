package com.example.bai1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(List.of(
                Map.of("id", 1, "name", "Nguyen Van A", "role", "ROLE_ADMIN"),
                Map.of("id", 2, "name", "Tran Thi B", "role", "ROLE_USER")
        ));
    }
}