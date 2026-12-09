
package com.example.myDailyAssisant.controller;

import com.example.myDailyAssisant.model.RecipeRequest;
import com.example.myDailyAssisant.model.RecipeResponse;
import com.example.myDailyAssisant.service.RecipeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @PostMapping("/suggest")
    public RecipeResponse suggestRecipes(
            @RequestBody RecipeRequest request) throws JsonProcessingException {

        return recipeService.suggestRecipes(request);
    }
}
