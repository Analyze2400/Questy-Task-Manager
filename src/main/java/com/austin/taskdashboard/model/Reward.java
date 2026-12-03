package com.austin.taskdashboard.model;

public class Reward {

    private int id;
    private String name;
    private int currencyCost;
    private Recipe recipe;

    public Reward(String name, int currencyCost, Recipe recipe) {
        this.name = name;
        this.currencyCost = currencyCost;
        this.recipe = recipe;
    }

    public boolean hasCurrencyCost() {
        return currencyCost > 0;
    }

    public boolean hasRecipe() {
        return recipe != null;
    }

    // --- Getters ---

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCurrencyCost() {
        return currencyCost;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    // --- Setters ---

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCurrencyCost(int currencyCost) {
        this.currencyCost = currencyCost;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }
}