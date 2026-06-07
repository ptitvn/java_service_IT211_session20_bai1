package com.example.bai1.service;

import com.example.bai1.entity.Employee;
import com.example.bai1.entity.Token;
import com.example.bai1.repository.TokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler {

    private final TokenRepository tokenRepository;

    @Override
    public void logout(HttpServletRequest request,
                       HttpServletResponse response,
                       Authentication authentication) {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return;

        String jwt = authHeader.substring(7);

        tokenRepository.findByTokenValue(jwt).ifPresent(token -> {
            Employee employee = token.getEmployee();

            // BẮT BUỘC Stream API: cập nhật toàn bộ token hợp lệ
            List<Token> validTokens = tokenRepository
                    .findAllValidTokensByEmployee(employee.getId());

            List<Token> updatedTokens = validTokens.stream()
                    .peek(t -> {
                        t.setRevoked(true);
                        t.setExpired(true);
                    })
                    .collect(Collectors.toList());

            tokenRepository.saveAll(updatedTokens);
        });
    }
}