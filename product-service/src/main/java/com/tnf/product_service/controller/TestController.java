package com.tnf.product_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Value;
@RestController
@RequestMapping("/test")
public class TestController {
     @Value("${message}")
    private String message;

    @Value("${my.name}")
    private String team;

    @GetMapping("/hemanth")
    public String config(){
        return  message +"-" + team;
    }
}
