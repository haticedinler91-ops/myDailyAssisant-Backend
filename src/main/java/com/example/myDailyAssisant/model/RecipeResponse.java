
package com.example.myDailyAssisant.model;

import java.util.List;

public class RecipeResponse {

    private List<Recipe> recipes;

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes;
    }

    public static class Recipe {

        private String name;
        private int preparationTime;

        // Kullanıcının elinde bulunan malzemeler
        private List<String> availableIngredients;

        // Kullanıcının eksik olduğu malzemeler
        private List<String> missingIngredients;

        // Tarifin hazırlanışı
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

        public List<String> getAvailableIngredients() {
            return availableIngredients;
        }

        public void setAvailableIngredients(
                List<String> availableIngredients) {
            this.availableIngredients = availableIngredients;
        }

        public List<String> getMissingIngredients() {
            return missingIngredients;
        }

        public void setMissingIngredients(
                List<String> missingIngredients) {
            this.missingIngredients = missingIngredients;
        }

        public List<String> getInstructions() {
            return instructions;
        }

        public void setInstructions(List<String> instructions) {
            this.instructions = instructions;
        }
    }
}
