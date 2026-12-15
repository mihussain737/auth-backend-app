package com.auth_app.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class TokenBlackListService {

    private final Map<String,Long> blackListToken=new ConcurrentHashMap<>();

    public void addTokenToBlackList(String token,Long expirationTime){
        log.info("Adding token to blacklist: {}", token);
        blackListToken.put(token,expirationTime);
    }

    public boolean isTokenBlacklisted(String token){
        log.info("Checking if token is blacklisted: {}", token);
        return blackListToken.containsKey(token);
    }

    @Scheduled(fixedRate = 600000)
    public void removeExpiredTokens() {
        log.info("Removing expired tokens");
        long currentTime = System.currentTimeMillis();
        blackListToken.entrySet().removeIf(
                entry -> entry.getValue() <= currentTime
        );
    }
}
