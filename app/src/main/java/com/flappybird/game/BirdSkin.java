package com.flappybird.game;

import android.graphics.Color;

public enum BirdSkin {
    YELLOW("Yellow Bird", Color.YELLOW, Color.rgb(255, 140, 0), 0),
    RED("Red Bird", Color.RED, Color.rgb(139, 69, 19), 50),
    BLUE("Blue Bird", Color.BLUE, Color.rgb(255, 140, 0), 100),
    GREEN("Green Bird", Color.GREEN, Color.rgb(255, 140, 0), 150),
    PURPLE("Purple Bird", Color.rgb(128, 0, 128), Color.rgb(255, 140, 0), 200),
    ORANGE("Orange Bird", Color.rgb(255, 165, 0), Color.rgb(139, 69, 19), 300),
    PINK("Pink Bird", Color.rgb(255, 192, 203), Color.rgb(255, 140, 0), 400),
    RAINBOW("Rainbow Bird", Color.rgb(255, 0, 255), Color.rgb(215,215,0), 500);

    private final String name;
    private final int bodyColor;
    private final int beakColor;
    private final int price;

    BirdSkin(String name, int bodyColor, int beakColor, int price) {
        this.name = name;
        this.bodyColor = bodyColor;
        this.beakColor = beakColor;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public int getBodyColor() {
        return bodyColor;
    }

    public int getBeakColor() {
        return beakColor;
    }

    public int getPrice() {
        return price;
    }

    public boolean isFree() {
        return price == 0;
    }
}
