package com.example.bai1.repository;

import com.example.bai1.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenValue(String tokenValue);

    @Query("""
        SELECT t FROM Token t
        WHERE t.employee.id = :empId
        AND (t.revoked = false OR t.expired = false)
    """)
    List<Token> findAllValidTokensByEmployee(@Param("empId") Long empId);
}