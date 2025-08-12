package com.flappybird.game;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;

public class Pipe {
    private float x, y;
    private int width;
    private int gapHeight;
    private int screenHeight;
    private Paint paint;
    private Paint detailPaint;
    private Rect topPipe, bottomPipe;
    private boolean scored = false;

    private static final int PIPE_WIDTH = 120;
    private static final float PIPE_SPEED = 5f;

    public Pipe(float x, float y, int gapHeight, int screenHeight) {
        this.x = x;
        this.y = y; // This is the top of the gap
        this.width = PIPE_WIDTH;
        this.gapHeight = gapHeight;
        this.screenHeight = screenHeight;

        paint = new Paint();
        paint.setColor(Color.GREEN);
        paint.setAntiAlias(true);

        detailPaint = new Paint();
        detailPaint.setColor(Color.DKGRAY);
        detailPaint.setStrokeWidth(3);
        detailPaint.setAntiAlias(true);

        topPipe = new Rect();
        bottomPipe = new Rect();
        updateRects();
    }

    public void update() {
        x -= PIPE_SPEED;
        updateRects();
    }

    public void render(Canvas canvas) {
        // Draw top pipe
        canvas.drawRect(topPipe, paint);

        // Draw bottom pipe
        canvas.drawRect(bottomPipe, paint);

        // Add pipe details for better visual
        // Top pipe outline
        canvas.drawLine(topPipe.left, topPipe.top, topPipe.left, topPipe.bottom, detailPaint);
        canvas.drawLine(topPipe.right, topPipe.top, topPipe.right, topPipe.bottom, detailPaint);
        canvas.drawLine(topPipe.left, topPipe.bottom - 20, topPipe.right, topPipe.bottom - 20, detailPaint);

        // Bottom pipe outline  
        canvas.drawLine(bottomPipe.left, bottomPipe.top, bottomPipe.left, bottomPipe.bottom, detailPaint);
        canvas.drawLine(bottomPipe.right, bottomPipe.top, bottomPipe.right, bottomPipe.bottom, detailPaint);
        canvas.drawLine(bottomPipe.left, bottomPipe.top + 20, bottomPipe.right, bottomPipe.top + 20, detailPaint);
    }

    private void updateRects() {
        // Top pipe: from screen top to gap start
        topPipe.set((int)x, 0, (int)(x + width), (int)y);

        // Bottom pipe: from gap end to screen bottom (minus ground)
        bottomPipe.set((int)x, (int)(y + gapHeight), (int)(x + width), screenHeight - 100);
    }

    public boolean collidesWith(Bird bird) {
        Rect birdRect = bird.getRect();
        return Rect.intersects(birdRect, topPipe) || Rect.intersects(birdRect, bottomPipe);
    }

    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public int getWidth() { return width; }
    public boolean isScored() { return scored; }

    // Setters
    public void setScored(boolean scored) { this.scored = scored; }
}
