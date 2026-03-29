package com.example.plutowiki;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Enemy implements Serializable {
    private String id;
    private String name;
    private String imagePath;
    private String description;
    private boolean isBoss;
    private List<EnemyMove> moves; // Список ходов для противника

    public Enemy() {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = "";
        this.description = "";
        this.imagePath = "";
        this.isBoss = false;
        this.moves = new ArrayList<>();
    }

    public Enemy(String name, String description, boolean isBoss) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.isBoss = isBoss;
        this.imagePath = "";
        this.moves = new ArrayList<>();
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

    public boolean isBoss() { return isBoss; }
    public void setBoss(boolean boss) { isBoss = boss; }

    public List<EnemyMove> getMoves() { return moves; }
    public void setMoves(List<EnemyMove> moves) { this.moves = moves; }

    // Внутренний класс для хода противника
    public static class EnemyMove implements Serializable {
        private String id;
        private String imagePath;
        private String description;

        public EnemyMove() {
            this.id = java.util.UUID.randomUUID().toString();
            this.imagePath = "";
            this.description = "";
        }

        public EnemyMove(String description, String imagePath) {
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
}