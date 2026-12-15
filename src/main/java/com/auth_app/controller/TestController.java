package com.auth_app.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/user")
    public String test(){
        return "Test User API is working!";
    }

    @GetMapping("/admin")
    public String testAdmin(){
        return "Test Admin API is working!";
    }

    @GetMapping("/public")
    public String testPublic(){
        return "Test Public API is working!";
    }
}
