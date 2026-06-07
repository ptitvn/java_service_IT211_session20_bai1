package com.example.bai1.service;

import com.example.bai1.dto.AuthResponse;
import com.example.bai1.dto.LoginRequest;
import com.example.bai1.entity.Employee;
import com.example.bai1.entity.Token;
import com.example.bai1.entity.TokenType;
import com.example.bai1.repository.EmployeeRepository;
import com.example.bai1.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên"));

        String accessToken  = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        saveToken(employee, accessToken, TokenType.ACCESS);
        saveToken(employee, refreshToken, TokenType.REFRESH);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(String refreshToken) {
        Token storedToken = tokenRepository.findByTokenValue(refreshToken)
                .filter(t -> !t.isRevoked() && !t.isExpired())
                .orElseThrow(() -> new RuntimeException("Refresh token không hợp lệ hoặc đã hết hạn"));

        Employee employee = storedToken.getEmployee();
        String newAccessToken = jwtService.generateAccessToken(employee);
        saveToken(employee, newAccessToken, TokenType.ACCESS);

        return new AuthResponse(newAccessToken, refreshToken);
    }

    private void saveToken(Employee employee, String value, TokenType type) {
        Token token = Token.builder()
                .employee(employee)
                .tokenValue(value)
                .tokenType(type)
                .revoked(false)
                .expired(false)
                .build();
        tokenRepository.save(token);
    }
}