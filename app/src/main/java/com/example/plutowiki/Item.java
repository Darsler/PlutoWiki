package com.example.plutowiki;

import java.io.Serializable;

public class Item implements Serializable {
    private String id;
    private String imagePath;
    private String description;

    public Item() {
        this.id = java.util.UUID.randomUUID().toString();
        this.imagePath = "";
        this.description = "";
    }

    public Item(String description, String imagePath) {
        this.id = java.util.UUID.randomUUID().toString();
        this.description = description;
        this.imagePath = imagePath;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}