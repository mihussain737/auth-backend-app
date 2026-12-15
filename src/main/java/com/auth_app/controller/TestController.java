package com.auth_app.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Date;

@RestController
@RequestMapping("/api/test")
@Slf4j
public class TestController {

    @GetMapping("/user")
    public String test(){
        log.info("test user api called at: "+ LocalDateTime.now());
        return "Test User API is working!";
    }

    @GetMapping("/admin")
    public String testAdmin(){
        log.info("test admin api called at: "+ LocalDateTime.now());
        return "Test Admin API is working!";
    }

    @GetMapping("/public")
    public String testPublic(){
        log.info("test public api called at: "+ LocalDateTime.now());
        return "Test Public API is working!";
    }
}
