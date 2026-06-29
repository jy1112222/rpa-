package com.example.rpacore.service;

public interface TokenService {
    
    void saveToken(String username, String token, long expirationSeconds);
    
    void removeToken(String username);
    
    String getToken(String username);
    
    boolean validateTokenInRedis(String username, String token);
}
