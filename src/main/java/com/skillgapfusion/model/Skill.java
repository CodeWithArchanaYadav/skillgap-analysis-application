package com.skillgapfusion.model;

import java.util.ArrayList;
import java.util.List;

public class Skill {
    private String name;
    private String category;
    private int currentLevel;
    private int requiredLevel;
    private List<String> keywords = new ArrayList<>();

    public Skill() {
    }

    public Skill(String name, String category, int currentLevel, int requiredLevel, List<String> keywords) {
        this.name = name;
        this.category = category;
        this.currentLevel = currentLevel;
        this.requiredLevel = requiredLevel;
        this.keywords = keywords;
    }

    public int getGap() {
        return Math.max(0, requiredLevel - currentLevel);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(int requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }
}
