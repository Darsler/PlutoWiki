package com.example.plutowiki;

import java.io.Serializable;

public class MainContentItem implements Serializable {
    private String id;
    private String type; // "text" или "image"
    private String text;
    private String imagePath;

    public MainContentItem() {
        this.id = java.util.UUID.randomUUID().toString();
        this.type = "text";
        this.text = "";
        this.imagePath = "";
    }

    public MainContentItem(String type, String text, String imagePath) {
        this.id = java.util.UUID.randomUUID().toString();
        this.type = type;
        this.text = text;
        this.imagePath = imagePath;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}