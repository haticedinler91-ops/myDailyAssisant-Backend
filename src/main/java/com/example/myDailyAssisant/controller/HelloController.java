package com.example.myDailyAssisant.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {  @GetMapping("/api/ingredients")
public String getIngredients() {
    return "Malzeme listesi başarıyla getirildi!";
}
}
