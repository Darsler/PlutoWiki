package com.example.plutowiki;

import java.io.Serializable;

public class Effect implements Serializable {
    private String id;
    private String name;
    private String imagePath;
    private String description;
    private EffectType type;

    public enum EffectType {
        PLAYER_BUFF("Эффекты игрока (бафы)"),
        PLAYER_DEBUFF("Эффекты игрока (дебафы)"),
        ENEMY_EFFECT("Эффекты противников"),
        CURSE("Проклятия");

        private String title;

        EffectType(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }

    public Effect() {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = "";
        this.description = "";
        this.imagePath = "";
        this.type = EffectType.PLAYER_BUFF;
    }

    public Effect(String name, String description, EffectType type) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.type = type;
        this.imagePath = "";
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public EffectType getType() { return type; }
    public void setType(EffectType type) { this.type = type; }
}