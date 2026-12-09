package com.example.myDailyAssisant.model;

import java.util.List;

public class Recipe {

        private String name;
        private int preparationTime;
        private List<String> ingredients;
        private List<String> instructions;

        public String getName() {
        return name;
    }

        public void setName(String name) {
        this.name = name;
    }

        public int getPreparationTime() {
        return preparationTime;
    }

        public void setPreparationTime(int preparationTime) {
        this.preparationTime = preparationTime;
    }

        public List<String> getIngredients() {
        return ingredients;
    }

        public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
    }

        public List<String> getInstructions() {
        return instructions;
    }

        public void setInstructions(List<String> instructions) {
        this.instructions = instructions;
    }
    }

