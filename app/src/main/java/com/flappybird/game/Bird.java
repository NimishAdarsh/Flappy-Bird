package com.flappybird.game;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;

public class Bird {
    private float x, y;
    private float velocityY;
    private int width, height;
    private Paint paint;
    private Paint beakPaint;
    private Rect rect;
    private BirdSkin currentSkin;

    // Bird physics constants
    private static final float GRAVITY = 0.8f;
    private static final float JUMP_STRENGTH = -15f;
    private static final int BIRD_SIZE = 60;

    public Bird(float x, float y, BirdSkin skin) {
        this.x = x;
        this.y = y;
        this.velocityY = 0;
        this.width = BIRD_SIZE;
        this.height = BIRD_SIZE;
        this.currentSkin = skin != null ? skin : BirdSkin.YELLOW; // Default skin

        // Initialize paint objects
        paint = new Paint();
        paint.setAntiAlias(true);

        beakPaint = new Paint();
        beakPaint.setAntiAlias(true);

        rect = new Rect();
        updateRect();
        updateSkinColors();
    }

    private void updateSkinColors() {
        paint.setColor(currentSkin.getBodyColor());
        beakPaint.setColor(currentSkin.getBeakColor());
    }

    public void setSkin(BirdSkin skin) {
        this.currentSkin = skin;
        updateSkinColors();
    }

    public BirdSkin getCurrentSkin() {
        return currentSkin;
    }

    public void update() {
        // Apply gravity
        velocityY += GRAVITY;

        // Update position
        y += velocityY;

        // Limit velocity to prevent too fast falling
        if (velocityY > 20) {
            velocityY = 20;
        }

        updateRect();
    }

    public void jump() {
        velocityY = JUMP_STRENGTH;
    }

    public void render(Canvas canvas) {
        // Draw bird body as a circle
        canvas.drawCircle(x + width/2, y + height/2, width/2, paint);

        // Draw beak
        canvas.drawRect(x + width - 10, y + height/2 - 5, x + width + 15, y + height/2 + 5, beakPaint);

        // Draw eye
        Paint eyePaint = new Paint();
        eyePaint.setColor(Color.WHITE);
        eyePaint.setAntiAlias(true);
        canvas.drawCircle(x + width/2 + 8, y + height/2 - 8, 8, eyePaint);

        // Draw pupil
        Paint pupilPaint = new Paint();
        pupilPaint.setColor(Color.BLACK);
        pupilPaint.setAntiAlias(true);
        canvas.drawCircle(x + width/2 + 10, y + height/2 - 6, 4, pupilPaint);
    }

    private void updateRect() {
        rect.set((int)x, (int)y, (int)(x + width), (int)(y + height));
    }

    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Rect getRect() { return rect; }

    // Setters
    public void setY(float y) {
        this.y = y;
        updateRect();
    }

    public void reset(float x, float y) {
        this.x = x;
        this.y = y;
        this.velocityY = 0;
        updateRect();
    }
}
