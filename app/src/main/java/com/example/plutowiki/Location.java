package com.example.plutowiki;

import java.io.Serializable;

public class Location implements Serializable {
    private String id;
    private String name;
    private String description;
    private String imagePath; // основная картинка
    private String secondImagePath; // вторая картинка
    private boolean isMainLocation;

    public Location() {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = "";
        this.description = "";
        this.imagePath = "";
        this.secondImagePath = "";
        this.isMainLocation = false;
    }

    public Location(String name, String description, boolean isMainLocation) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.imagePath = "";
        this.secondImagePath = "";
        this.isMainLocation = isMainLocation;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getSecondImagePath() { return secondImagePath; }
    public void setSecondImagePath(String secondImagePath) { this.secondImagePath = secondImagePath; }

    public boolean isMainLocation() { return isMainLocation; }
    public void setMainLocation(boolean mainLocation) { isMainLocation = mainLocation; }
}