package com.tarena.fly;

import java.util.Random;

/** �۷� */
public class Bee extends FlyingObject implements Award{
	private int xSpeed = 1;   //x�����ƶ��ٶ�
	private int ySpeed = 2;   //y�����ƶ��ٶ�
	private int awardType;    //��������
	
	/** ��ʼ������ */
	public Bee(){
		this.image = ShootGame.bee;
		width = image.getWidth();
		height = image.getHeight();
		y = -height;
		Random rand = new Random();
		x = rand.nextInt(ShootGame.WIDTH - width);
		awardType = rand.nextInt(2);   //��ʼ��ʱ������
	}
	
	/** ��ý������� */
	public int getType(){
		return awardType;
	}

	/** Խ�紦�� */
	@Override
	public boolean outOfBounds() {
		return y>ShootGame.HEIGHT;
	}

	/** �ƶ�����б�ŷ� */
	@Override
	public void step() {      
		x += xSpeed;
		y += ySpeed;
		if(x > ShootGame.WIDTH-width){  
			xSpeed = -1;
		}
		if(x < 0){
			xSpeed = 1;
		}
	}
	
	/** 设置垂直速度 */
	public void setYSpeed(int ySpeed) {
		this.ySpeed = ySpeed;
	}
	
	/** 获取垂直速度 */
	public int getYSpeed() {
		return ySpeed;
	}
	
	/** 设置水平速度 */
	public void setXSpeed(int xSpeed) {
		this.xSpeed = xSpeed;
	}
	
	/** 获取水平速度 */
	public int getXSpeed() {
		return xSpeed;
	}
}