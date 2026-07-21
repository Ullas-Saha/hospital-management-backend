package com.derpstack.hospital_management_system_backend.service;

import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {
    String extractName(String token);

    String generateSessionToken(UserDetails userDetails);

    String generateRefreshToken(UserDetails userDetails);

    boolean isTokenValid(String token, UserDetails userDetails);
}
