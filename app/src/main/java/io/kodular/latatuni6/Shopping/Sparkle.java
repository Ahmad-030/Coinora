package io.kodular.latatuni6.Shopping;

public class Sparkle {
    public float x;
    public float y;
    public float alpha;
    public float size;
    public float dy;

    public Sparkle(float x, float y) {
        this.x = x;
        this.y = y;
        this.alpha = 1.0f;
        this.size = 6 + (float)(Math.random() * 8);
        this.dy = -2f - (float)(Math.random() * 3);
    }

    public void update() {
        y += dy;
        alpha -= 0.04f;
    }

    public boolean isDead() {
        return alpha <= 0;
    }
}