package io.kodular.latatuni6.Shopping;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    public interface GameListener {
        void onScoreChanged(int score);
        void onGameOver(int score);
    }

    private GameListener listener;

    // Game state
    private boolean running = false;
    private int score = 0;
    private float speed = 6f;
    private int frameCount = 0;
    private int spawnInterval = 60;

    // Basket
    private float basketX;
    private float basketWidth;
    private float basketHeight;
    private float basketY;
    private float touchX = -1;

    // Coins & effects
    private final List<Coin> coins = new ArrayList<>();
    private final List<Sparkle> sparkles = new ArrayList<>();
    private final Random random = new Random();

    // Background stars
    private float[] starX, starY, starR;

    // Paint objects
    private final Paint bgPaint = new Paint();
    private final Paint coinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint coinShinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bonusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bonusGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint basketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint basketRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sparklePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // Handler for game loop
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            if (running) {
                update();
                invalidate();
                handler.postDelayed(this, 16); // ~60fps
            }
        }
    };

    public GameView(Context context) {
        super(context);
        init();
    }

    public GameView(Context context, android.util.AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        coinPaint.setColor(0xFFFFD700);
        coinPaint.setStyle(Paint.Style.FILL);

        coinShinePaint.setColor(0xFFFFFFAA);
        coinShinePaint.setStyle(Paint.Style.FILL);
        coinShinePaint.setAlpha(120);

        bonusPaint.setColor(0xFFFF6FFF);
        bonusPaint.setStyle(Paint.Style.FILL);

        bonusGlowPaint.setColor(0xFFFF6FFF);
        bonusGlowPaint.setStyle(Paint.Style.FILL);
        bonusGlowPaint.setAlpha(60);

        basketPaint.setColor(0xFF3D5AFE);
        basketPaint.setStyle(Paint.Style.FILL);

        basketRimPaint.setColor(0xFFFFD700);
        basketRimPaint.setStyle(Paint.Style.STROKE);
        basketRimPaint.setStrokeWidth(4f);

        starPaint.setColor(0xFFFFFFFF);
        starPaint.setStyle(Paint.Style.FILL);

        sparklePaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(0xFFFFD700);
        textPaint.setTextSize(36f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        shadowPaint.setColor(0x44000000);
        shadowPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        basketWidth = w * 0.25f;
        basketHeight = 36f;
        basketX = w / 2f - basketWidth / 2f;
        basketY = h - 100f;

        // Init stars
        int starCount = 60;
        starX = new float[starCount];
        starY = new float[starCount];
        starR = new float[starCount];
        for (int i = 0; i < starCount; i++) {
            starX[i] = random.nextFloat() * w;
            starY[i] = random.nextFloat() * h;
            starR[i] = 1f + random.nextFloat() * 2f;
        }
    }

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    public void startGame() {
        score = 0;
        speed = 6f;
        frameCount = 0;
        spawnInterval = 60;
        coins.clear();
        sparkles.clear();
        running = true;
        handler.post(gameLoop);
    }

    public void stopGame() {
        running = false;
        handler.removeCallbacks(gameLoop);
    }

    private void update() {
        frameCount++;
        int w = getWidth();
        int h = getHeight();

        // Move basket toward touch
        if (touchX >= 0) {
            float targetX = touchX - basketWidth / 2f;
            float dx = targetX - basketX;
            basketX += dx * 0.25f;
            basketX = Math.max(0, Math.min(w - basketWidth, basketX));
        }

        // Increase difficulty over time
        if (frameCount % 300 == 0) {
            speed = Math.min(speed + 0.5f, 18f);
            spawnInterval = Math.max(spawnInterval - 3, 25);
        }

        // Spawn coins
        if (frameCount % spawnInterval == 0) {
            float cx = 40 + random.nextFloat() * (w - 80);
            boolean bonus = random.nextFloat() < 0.15f;
            float coinSpeed = speed + random.nextFloat() * 2f;
            coins.add(new Coin(cx, -40, coinSpeed, bonus));
        }

        // Update coins
        Iterator<Coin> it = coins.iterator();
        while (it.hasNext()) {
            Coin coin = it.next();
            coin.y += coin.speed;

            // Check basket collision
            if (coin.active && coin.y + coin.radius >= basketY &&
                    coin.y - coin.radius <= basketY + basketHeight &&
                    coin.x >= basketX - coin.radius &&
                    coin.x <= basketX + basketWidth + coin.radius) {

                coin.active = false;
                int points = coin.isBonus ? 30 : 10;
                score += points;
                if (listener != null) listener.onScoreChanged(score);

                // Spawn sparkles
                for (int i = 0; i < 8; i++) {
                    float sx = coin.x + (random.nextFloat() - 0.5f) * 40;
                    float sy = basketY;
                    sparkles.add(new Sparkle(sx, sy));
                }
                it.remove();
                continue;
            }

            // Coin missed - game over
            if (coin.y - coin.radius > h) {
                running = false;
                handler.removeCallbacks(gameLoop);
                if (listener != null) listener.onGameOver(score);
                it.remove();
                return;
            }
        }

        // Update sparkles
        Iterator<Sparkle> si = sparkles.iterator();
        while (si.hasNext()) {
            Sparkle s = si.next();
            s.update();
            if (s.isDead()) si.remove();
        }

        // Twinkle stars
        for (int i = 0; i < starX.length; i++) {
            starY[i] += 0.3f;
            if (starY[i] > h) starY[i] = 0;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();

        // Background gradient
        LinearGradient bg = new LinearGradient(0, 0, 0, h,
                0xFF1A0A3C, 0xFF2D1B69, Shader.TileMode.CLAMP);
        bgPaint.setShader(bg);
        canvas.drawRect(0, 0, w, h, bgPaint);

        // Stars
        for (int i = 0; i < starX.length; i++) {
            float alpha = 0.4f + 0.6f * (float)Math.sin(frameCount * 0.05f + i);
            starPaint.setAlpha((int)(alpha * 200));
            canvas.drawCircle(starX[i], starY[i], starR[i], starPaint);
        }

        // Draw sparkles
        for (Sparkle s : sparkles) {
            sparklePaint.setColor(0xFFFFD700);
            sparklePaint.setAlpha((int)(s.alpha * 255));
            canvas.drawCircle(s.x, s.y, s.size, sparklePaint);
        }

        // Draw coins
        for (Coin coin : coins) {
            if (!coin.active) continue;

            if (coin.isBonus) {
                // Glow ring
                bonusGlowPaint.setAlpha((int)(60 + 40 * Math.sin(frameCount * 0.1f)));
                canvas.drawCircle(coin.x, coin.y, coin.radius + 10, bonusGlowPaint);
                canvas.drawCircle(coin.x, coin.y, coin.radius, bonusPaint);
                // Inner shine
                coinShinePaint.setAlpha(100);
                canvas.drawCircle(coin.x - coin.radius * 0.25f,
                        coin.y - coin.radius * 0.25f,
                        coin.radius * 0.3f, coinShinePaint);
            } else {
                canvas.drawCircle(coin.x, coin.y, coin.radius, coinPaint);
                // Inner shine
                coinShinePaint.setAlpha(120);
                canvas.drawCircle(coin.x - coin.radius * 0.25f,
                        coin.y - coin.radius * 0.25f,
                        coin.radius * 0.3f, coinShinePaint);
            }
        }

        // Draw basket shadow
        shadowPaint.setAlpha(60);
        RectF shadowRect = new RectF(basketX + 4, basketY + 4,
                basketX + basketWidth + 4, basketY + basketHeight + 4);
        canvas.drawRoundRect(shadowRect, 18, 18, shadowPaint);

        // Draw basket body
        RectF basketRect = new RectF(basketX, basketY,
                basketX + basketWidth, basketY + basketHeight);
        canvas.drawRoundRect(basketRect, 18, 18, basketPaint);

        // Basket rim highlight
        canvas.drawRoundRect(basketRect, 18, 18, basketRimPaint);

        // Basket label
        textPaint.setTextSize(20f);
        textPaint.setColor(0xFFFFD700);
        canvas.drawText("🧺", basketX + basketWidth / 2f, basketY + 26, textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                touchX = event.getX();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                touchX = -1;
                break;
        }
        return true;
    }
}