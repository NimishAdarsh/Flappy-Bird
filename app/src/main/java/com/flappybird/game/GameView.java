package com.flappybird.game;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.util.ArrayList;
import java.util.Random;

public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    private GameThread gameThread;
    private Context context;

    // Game objects
    private Bird bird;
    private ArrayList<Pipe> pipes;
    private Random random;
    private CoinManager coinManager;

    // Game state: 0 = menu, 1 = playing, 2 = game over, 3 = shop
    private int gameState;
    private int score;
    private int highScore;

    // Display dimensions
    private int screenWidth;
    private int screenHeight;

    // Paint objects
    private Paint scorePaint;
    private Paint titlePaint;
    private Paint instructionPaint;
    private Paint coinPaint;
    private Paint buttonPaint;
    private Paint buttonTextPaint;

    // Pipe spacing
    private static final int PIPE_SPACING = 700;
    private static final int PIPE_GAP = 500;
    private int lastPipeX = 0;

    // Shop variables
    private int shopScrollY = 0;
    private static final int SHOP_ITEM_HEIGHT = 120;
    private static final int SHOP_MARGIN = 50;

    // Button rectangles
    private Rect shopButtonRect;
    private Rect backButtonRect;
    private ArrayList<Rect> skinButtonRects;

    public GameView(Context context) {
        super(context);
        this.context = context;
        getHolder().addCallback(this);
        setFocusable(true);

        initializeGame();
        loadHighScore();
    }

    private void initializeGame() {
        pipes = new ArrayList<>();
        random = new Random();
        gameState = 0;
        score = 0;

        coinManager = new CoinManager(context);

        // Initialize paint objects
        scorePaint = new Paint();
        scorePaint.setColor(Color.RED);
        scorePaint.setTextSize(80);
        scorePaint.setTypeface(Typeface.DEFAULT_BOLD);
        scorePaint.setAntiAlias(true);
        scorePaint.setShadowLayer(5, 2, 2, Color.BLACK);

        titlePaint = new Paint();
        titlePaint.setColor(Color.YELLOW);
        titlePaint.setTextSize(120);
        titlePaint.setTypeface(Typeface.DEFAULT_BOLD);
        titlePaint.setAntiAlias(true);
        titlePaint.setShadowLayer(5, 3, 3, Color.BLACK);

        instructionPaint = new Paint();
        instructionPaint.setColor(Color.WHITE);
        instructionPaint.setTextSize(50);
        instructionPaint.setTypeface(Typeface.DEFAULT_BOLD);
        instructionPaint.setAntiAlias(true);
        instructionPaint.setShadowLayer(3, 2, 2, Color.BLACK);

        coinPaint = new Paint();
        coinPaint.setColor(Color.YELLOW);
        coinPaint.setTextSize(60);
        coinPaint.setTypeface(Typeface.DEFAULT_BOLD);
        coinPaint.setAntiAlias(true);
        coinPaint.setShadowLayer(3, 2, 2, Color.BLACK);

        buttonPaint = new Paint();
        buttonPaint.setColor(Color.rgb(0, 150, 0));
        buttonPaint.setAntiAlias(true);

        buttonTextPaint = new Paint();
        buttonTextPaint.setColor(Color.WHITE);
        buttonTextPaint.setTextSize(40);
        buttonTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        buttonTextPaint.setAntiAlias(true);
        buttonTextPaint.setTextAlign(Paint.Align.CENTER);

        skinButtonRects = new ArrayList<>();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        screenWidth = getWidth();
        screenHeight = getHeight();

        bird = new Bird(screenWidth / 4, screenHeight / 2, coinManager.getSelectedSkin());

        // Initialize button rectangles
        shopButtonRect = new Rect(screenWidth - 200, screenHeight - 150, screenWidth - 50, screenHeight - 100);
        backButtonRect = new Rect(50, 50, 200, 120);

        gameThread = new GameThread(holder);
        gameThread.setRunning(true);
        gameThread.start();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        if (gameThread != null) {
            gameThread.setRunning(false);
            while (retry) {
                try {
                    gameThread.join();
                    retry = false;
                } catch (InterruptedException e) {
                    // Try again
                }
            }
        }
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // Not used
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            int touchX = (int) event.getX();
            int touchY = (int) event.getY();

            if (gameState == 0) { // Menu
                if (shopButtonRect.contains(touchX, touchY)) {
                    gameState = 3; // Go to shop
                } else {
                    // Start game
                    gameState = 1;
                    bird.jump();
                    generateInitialPipes();
                }
            } else if (gameState == 1) { // Playing
                bird.jump();
            } else if (gameState == 2) { // Game over
                if (shopButtonRect.contains(touchX, touchY)) {
                    gameState = 3; // Go to shop
                } else {
                    // Restart game
                    restartGame();
                }
            } else if (gameState == 3) { // Shop
                if (backButtonRect.contains(touchX, touchY)) {
                    gameState = 0; // Back to menu
                } else {
                    // Check skin button clicks
                    handleShopClick(touchX, touchY);
                }
            }
        }
        return true;
    }

    private void handleShopClick(int touchX, int touchY) {
        BirdSkin[] skins = BirdSkin.values();
        for (int i = 0; i < skins.length && i < skinButtonRects.size(); i++) {
            if (skinButtonRects.get(i).contains(touchX, touchY)) {
                BirdSkin skin = skins[i];
                if (coinManager.isSkinPurchased(skin)) {
                    // Select this skin
                    coinManager.selectSkin(skin);
                    bird.setSkin(skin);
                } else {
                    // Try to purchase
                    if (coinManager.purchaseSkin(skin)) {
                        coinManager.selectSkin(skin);
                        bird.setSkin(skin);
                    }
                }
                break;
            }
        }
    }

    private void generateInitialPipes() {
        pipes.clear();
        lastPipeX = screenWidth + 200;

        for (int i = 0; i < 3; i++) {
            int pipeX = lastPipeX + (i * PIPE_SPACING);
            int pipeY = random.nextInt(screenHeight - PIPE_GAP - 200) + 100;
            pipes.add(new Pipe(pipeX, pipeY, PIPE_GAP, screenHeight));
        }
    }

    public void update() {
        if (gameState == 1) {
            bird.update();

            // Update pipes
            for (int i = pipes.size() - 1; i >= 0; i--) {
                Pipe pipe = pipes.get(i);
                pipe.update();

                // Check for collision
                if (pipe.collidesWith(bird)) {
                    gameOver();
                    return;
                }

                // Check for scoring
                if (!pipe.isScored() && pipe.getX() + pipe.getWidth() < bird.getX()) {
                    pipe.setScored(true);
                    score++;
                    // Add coins equal to score
                    coinManager.addCoins(1);
                }

                // Remove pipes that are off screen
                if (pipe.getX() + pipe.getWidth() < 0) {
                    pipes.remove(i);
                }
            }

            // Add new pipes
            if (pipes.size() > 0) {
                Pipe lastPipe = pipes.get(pipes.size() - 1);
                if (lastPipe.getX() < screenWidth - PIPE_SPACING) {
                    int pipeY = random.nextInt(screenHeight - PIPE_GAP - 200) + 100;
                    pipes.add(new Pipe(screenWidth + 100, pipeY, PIPE_GAP, screenHeight));
                }
            }

            // Check if bird hit ground or ceiling
            if (bird.getY() <= 0 || bird.getY() >= screenHeight - bird.getHeight() - 100) {
                gameOver();
            }
        }
    }

    public void render(Canvas canvas) {
        if (canvas != null) {
            // Draw background (sky blue)
            canvas.drawColor(Color.rgb(135, 206, 235));

            // Draw ground
            Paint groundPaint = new Paint();
            groundPaint.setColor(Color.rgb(34, 139, 34));
            canvas.drawRect(0, screenHeight - 100, screenWidth, screenHeight, groundPaint);

            if (gameState == 0) { // Menu
                renderMenu(canvas);
            } else if (gameState == 1) { // Playing
                renderGame(canvas);
            } else if (gameState == 2) { // Game over
                renderGameOver(canvas);
            } else if (gameState == 3) { // Shop
                renderShop(canvas);
            }
        }
    }

    private void renderMenu(Canvas canvas) {
        String title = "Flappy Bird";
        float titleWidth = titlePaint.measureText(title);
        canvas.drawText(title, (screenWidth - titleWidth) / 2, screenHeight / 3, titlePaint);

        String instruction = "Tap to Start";
        float instructionWidth = instructionPaint.measureText(instruction);
        canvas.drawText(instruction, (screenWidth - instructionWidth) / 2, screenHeight / 2, instructionPaint);

        String highScoreText = "High Score: " + highScore;
        float highScoreWidth = instructionPaint.measureText(highScoreText);
        canvas.drawText(highScoreText, (screenWidth - highScoreWidth) / 2, screenHeight / 2 + 100, instructionPaint);

        // Draw coins
        String coinText = "Coins: " + coinManager.getCoins();
        canvas.drawText(coinText, 50, 100, coinPaint);

        // Draw shop button
        canvas.drawRect(shopButtonRect, buttonPaint);
        canvas.drawText("SHOP", shopButtonRect.centerX(), shopButtonRect.centerY() + 15, buttonTextPaint);

        // Draw bird
        bird.render(canvas);
    }

    private void renderGame(Canvas canvas) {
        // Draw pipes
        for (Pipe pipe : pipes) {
            pipe.render(canvas);
        }

        // Draw bird
        bird.render(canvas);

        // Draw score
        String scoreText = String.valueOf(score);
        float scoreWidth = scorePaint.measureText(scoreText);
        canvas.drawText(scoreText, (screenWidth - scoreWidth) / 2, 100, scorePaint);

        // Draw coins in corner
        String coinText = "Coins: " + coinManager.getCoins();
        canvas.drawText(coinText, 50, screenHeight - 50, coinPaint);
    }

    private void renderGameOver(Canvas canvas) {
        // Draw pipes
        for (Pipe pipe : pipes) {
            pipe.render(canvas);
        }

        // Draw bird
        bird.render(canvas);

        // Game over text
        String gameOverText = "Game Over";
        float gameOverWidth = titlePaint.measureText(gameOverText);
        canvas.drawText(gameOverText, (screenWidth - gameOverWidth) / 2, screenHeight / 3, titlePaint);

        String finalScoreText = "Score: " + score;
        float finalScoreWidth = instructionPaint.measureText(finalScoreText);
        canvas.drawText(finalScoreText, (screenWidth - finalScoreWidth) / 2, screenHeight / 2, instructionPaint);

        String coinsEarnedText = "Coins Earned: " + score;
        float coinsEarnedWidth = instructionPaint.measureText(coinsEarnedText);
        canvas.drawText(coinsEarnedText, (screenWidth - coinsEarnedWidth) / 2, screenHeight / 2 + 60, instructionPaint);

        String highScoreText = "High Score: " + highScore;
        float highScoreWidth = instructionPaint.measureText(highScoreText);
        canvas.drawText(highScoreText, (screenWidth - highScoreWidth) / 2, screenHeight / 2 + 120, instructionPaint);

        String restartText = "Tap to Restart";
        float restartWidth = instructionPaint.measureText(restartText);
        canvas.drawText(restartText, (screenWidth - restartWidth) / 2, screenHeight / 2 + 200, instructionPaint);

        // Draw shop button
        canvas.drawRect(shopButtonRect, buttonPaint);
        canvas.drawText("SHOP", shopButtonRect.centerX(), shopButtonRect.centerY() + 15, buttonTextPaint);
    }

    private void renderShop(Canvas canvas) {
        // Shop background
        Paint shopBgPaint = new Paint();
        shopBgPaint.setColor(Color.rgb(50, 50, 50));
        canvas.drawRect(0, 0, screenWidth, screenHeight, shopBgPaint);

        // Shop title
        String shopTitle = "Bird Shop";
        float shopTitleWidth = titlePaint.measureText(shopTitle);
        canvas.drawText(shopTitle, (screenWidth - shopTitleWidth) / 2, 150, titlePaint);

        // Draw coins
        String coinText = "Coins: " + coinManager.getCoins();
        canvas.drawText(coinText, 50, 220, coinPaint);

        // Draw back button
        Paint backButtonPaint = new Paint();
        backButtonPaint.setColor(Color.RED);
        canvas.drawRect(backButtonRect, backButtonPaint);
        canvas.drawText("BACK", backButtonRect.centerX(), backButtonRect.centerY() + 15, buttonTextPaint);

        // Draw skins
        renderSkinShop(canvas);
    }

    private void renderSkinShop(Canvas canvas) {
        skinButtonRects.clear();
        BirdSkin[] skins = BirdSkin.values();
        int startY = 280;

        for (int i = 0; i < skins.length; i++) {
            BirdSkin skin = skins[i];
            int y = startY + (i * SHOP_ITEM_HEIGHT);

            // Skip if off screen
            if (y > screenHeight || y + SHOP_ITEM_HEIGHT < 0) {
                skinButtonRects.add(new Rect()); // Add empty rect to maintain index
                continue;
            }

            // Skin item background
            Paint itemBgPaint = new Paint();
            boolean isPurchased = coinManager.isSkinPurchased(skin);
            boolean isSelected = skin == coinManager.getSelectedSkin();

            if (isSelected) {
                itemBgPaint.setColor(Color.rgb(0, 200, 0)); // Green for selected
            } else if (isPurchased) {
                itemBgPaint.setColor(Color.rgb(100, 100, 100)); // Gray for owned
            } else {
                itemBgPaint.setColor(Color.rgb(150, 150, 150)); // Light gray for not owned
            }

            Rect itemRect = new Rect(SHOP_MARGIN, y, screenWidth - SHOP_MARGIN, y + SHOP_ITEM_HEIGHT - 10);
            canvas.drawRect(itemRect, itemBgPaint);
            skinButtonRects.add(new Rect(itemRect));

            // Draw bird preview with this skin
            Paint previewPaint = new Paint();
            previewPaint.setColor(skin.getBodyColor());
            previewPaint.setAntiAlias(true);
            canvas.drawCircle(80, y + SHOP_ITEM_HEIGHT/2, 25, previewPaint);

            // Draw beak
            Paint beakPreviewPaint = new Paint();
            beakPreviewPaint.setColor(skin.getBeakColor());
            beakPreviewPaint.setAntiAlias(true);
            canvas.drawRect(100, y + SHOP_ITEM_HEIGHT/2 - 5, 115, y + SHOP_ITEM_HEIGHT/2 + 5, beakPreviewPaint);

            // Skin name
            canvas.drawText(skin.getName(), 150, y + 40, instructionPaint);

            // Price or status
            String statusText;
            if (isSelected) {
                statusText = "EQUIPPED";
            } else if (isPurchased) {
                statusText = "OWNED";
            } else {
                statusText = skin.getPrice() + " coins";
            }

            Paint statusPaint = new Paint();
            statusPaint.setColor(isSelected ? Color.YELLOW : Color.WHITE);
            statusPaint.setTextSize(35);
            statusPaint.setAntiAlias(true);
            canvas.drawText(statusText, 150, y + 80, statusPaint);
        }
    }

    private void gameOver() {
        gameState = 2;
        if (score > highScore) {
            highScore = score;
            saveHighScore();
        }
    }

    private void restartGame() {
        gameState = 0;
        score = 0;
        bird.reset(screenWidth / 4, screenHeight / 2);
        bird.setSkin(coinManager.getSelectedSkin());
        pipes.clear();
    }

    private void loadHighScore() {
        android.content.SharedPreferences prefs = context.getSharedPreferences("FlappyBirdGame", Context.MODE_PRIVATE);
        highScore = prefs.getInt("highScore", 0);
    }

    private void saveHighScore() {
        android.content.SharedPreferences prefs = context.getSharedPreferences("FlappyBirdGame", Context.MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("highScore", highScore);
        editor.apply();
    }

    public void pause() {
        if (gameThread != null) {
            gameThread.setRunning(false);
        }
    }

    public void resume() {
        if (gameThread == null || !gameThread.isAlive()) {
            gameThread = new GameThread(getHolder());
            gameThread.setRunning(true);
            gameThread.start();
        }
    }

    public void cleanup() {
        if (gameThread != null) {
            gameThread.setRunning(false);
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                // Handle interruption
            }
        }
    }

    // Game thread class
    private class GameThread extends Thread {
        private SurfaceHolder surfaceHolder;
        private boolean running = false;
        private long targetFPS = 60;
        private long targetTime = 1000 / targetFPS;

        public GameThread(SurfaceHolder surfaceHolder) {
            this.surfaceHolder = surfaceHolder;
        }

        public void setRunning(boolean running) {
            this.running = running;
        }

        @Override
        public void run() {
            long startTime;
            long timeMillis;
            long waitTime;

            while (running) {
                startTime = System.nanoTime();
                Canvas canvas = null;

                try {
                    canvas = surfaceHolder.lockCanvas();
                    if (canvas != null) {
                        synchronized (surfaceHolder) {
                            update();
                            render(canvas);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (canvas != null) {
                        try {
                            surfaceHolder.unlockCanvasAndPost(canvas);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

                timeMillis = (System.nanoTime() - startTime) / 1000000;
                waitTime = targetTime - timeMillis;

                if (waitTime > 0) {
                    try {
                        sleep(waitTime);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}
