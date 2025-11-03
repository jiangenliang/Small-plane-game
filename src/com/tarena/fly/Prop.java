package com.tarena.fly;

import java.util.Random;
import java.awt.image.BufferedImage;

public class Prop extends FlyingObject {
    private static BufferedImage propImage;
    private int xSpeed = 1;
    private int ySpeed = 2;
    
    static {
        try {
            // 使用ShootGame类中已经加载的propImage
            propImage = ShootGame.propImage;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public Prop() {
        this.image = propImage;
        width = image.getWidth();
        height = image.getHeight();
        Random rand = new Random();
        x = rand.nextInt(ShootGame.WIDTH - width);
        y = -height;
    }
    
    @Override
    public void step() {
        x += xSpeed;
        y += ySpeed;
        if (x <= 0 || x >= ShootGame.WIDTH - width) {
            xSpeed = -xSpeed;
        }
    }
    
    @Override
    public boolean outOfBounds() {
        return y > ShootGame.HEIGHT;
    }
}