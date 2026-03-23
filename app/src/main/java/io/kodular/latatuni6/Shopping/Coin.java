package io.kodular.latatuni6.Shopping;

public class Coin {
    public float x;
    public float y;
    public float speed;
    public boolean isBonus;
    public int radius;
    public boolean active;

    public Coin(float x, float y, float speed, boolean isBonus) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.isBonus = isBonus;
        this.radius = isBonus ? 32 : 24;
        this.active = true;
    }
}