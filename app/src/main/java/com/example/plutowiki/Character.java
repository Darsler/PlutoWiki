package com.example.plutowiki;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Character implements Serializable {
    private String id;
    private String name;
    private String portraitPath; // портрет персонажа
    private String handsPath;    // изображение рук
    private String spellsPath;   // изображение со всеми заклинаниями
    private String description;
    private List<StartingItem> startingItems; // стартовые предметы
    private boolean isMainCharacter;

    public Character() {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = "";
        this.description = "";
        this.portraitPath = "";
        this.handsPath = "";
        this.spellsPath = "";
        this.startingItems = new ArrayList<>();
        this.isMainCharacter = false;
    }

    public Character(String name, String description, boolean isMainCharacter) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.portraitPath = "";
        this.handsPath = "";
        this.spellsPath = "";
        this.startingItems = new ArrayList<>();
        this.isMainCharacter = isMainCharacter;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPortraitPath() { return portraitPath; }
    public void setPortraitPath(String portraitPath) { this.portraitPath = portraitPath; }

    public String getHandsPath() { return handsPath; }
    public void setHandsPath(String handsPath) { this.handsPath = handsPath; }

    public String getSpellsPath() { return spellsPath; }
    public void setSpellsPath(String spellsPath) { this.spellsPath = spellsPath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<StartingItem> getStartingItems() { return startingItems; }
    public void setStartingItems(List<StartingItem> startingItems) { this.startingItems = startingItems; }

    public boolean isMainCharacter() { return isMainCharacter; }
    public void setMainCharacter(boolean mainCharacter) { isMainCharacter = mainCharacter; }

    // Внутренний класс для стартового предмета
    public static class StartingItem implements Serializable {
        private String id;
        private String name;

        public StartingItem() {
            this.id = java.util.UUID.randomUUID().toString();
            this.name = "";
        }

        public StartingItem(String name) {
            this.id = java.util.UUID.randomUUID().toString();
            this.name = name;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}