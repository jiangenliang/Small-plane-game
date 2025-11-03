package com.tarena.fly;

import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;

import java.util.Date;

public class ShootGame extends JPanel {
	public static final int WIDTH = 400; // ����
	public static final int HEIGHT = 654; // ����
	/** ��Ϸ�ĵ�ǰ״̬: START RUNNING PAUSE GAME_OVER */
	private int state;
	private static final int START = 0;
	private static final int RUNNING = 1;
	private static final int PAUSE = 2;
	private static final int GAME_OVER = 3;
	
	// �Ѷ�ѡ����
	public static final int EASY = 1;
	public static final int MEDIUM = 2;
	public static final int HARD = 3;
	private int difficulty = EASY; // Ĭ�ϵ�Ѷ
	private double enemySpeedMultiplier = 1.0; // �ж����ٶ�倍数
	
	// �道具系统
	private Prop prop = null; // 当前道具
	private long lastPropTime = 0; // 上次道具出现时间
	private static final long PROP_INTERVAL = 20000; // 道具出现间隔（毫秒）
	
	// 游戏时间限制
	private long gameStartTime = 0; // 游戏开始时间
	private static final long GAME_DURATION = 600000; // 游戏持续时间（10分钟，毫秒）

	private int score = 0; // �÷�
	private Timer timer; // ��ʱ��
	private int intervel = 1000 / 100; // ʱ����(����)

	public static BufferedImage background;
	public static BufferedImage start;
	public static BufferedImage airplane;
	public static BufferedImage bee;
	public static BufferedImage bullet;
	public static BufferedImage hero0;
	public static BufferedImage hero1;
	public static BufferedImage pause;
	public static BufferedImage gameover;
	public static BufferedImage propImage;

	private FlyingObject[] flyings = {}; // �л�����
	private Bullet[] bullets = {}; // �ӵ�����
	private Hero hero = new Hero(); // Ӣ�ۻ�

	static { // ��̬����飬��ʼ��ͼƬ��Դ
		try {
			background = ImageIO.read(ShootGame.class
					.getResource("background.png"));
			start = ImageIO.read(ShootGame.class.getResource("start.png"));
			airplane = ImageIO
					.read(ShootGame.class.getResource("airplane.png"));
			bee = ImageIO.read(ShootGame.class.getResource("bee.png"));
			bullet = ImageIO.read(ShootGame.class.getResource("bullet.png"));
			hero0 = ImageIO.read(ShootGame.class.getResource("hero0.png"));
			hero1 = ImageIO.read(ShootGame.class.getResource("hero1.png"));
			pause = ImageIO.read(ShootGame.class.getResource("pause.png"));
			gameover = ImageIO
					.read(ShootGame.class.getResource("gameover.png"));
			propImage = ImageIO.read(ShootGame.class.getResource("prop.png"));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/** �� */
	@Override
	public void paint(Graphics g) {
		g.drawImage(background, 0, 0, null); // ������ͼ
		paintHero(g); // ��Ӣ�ۻ�
		paintBullets(g); // ���ӵ�
		paintFlyingObjects(g); // ��������
		paintProp(g); // �鿴道具
		paintScore(g); // ������
		paintState(g); // ����Ϸ״̬
	}

	/** ��Ӣ�ۻ� */
	public void paintHero(Graphics g) {
		g.drawImage(hero.getImage(), hero.getX(), hero.getY(), null);
	}

	/** ���ӵ� */
	public void paintBullets(Graphics g) {
		for (int i = 0; i < bullets.length; i++) {
			Bullet b = bullets[i];
			g.drawImage(b.getImage(), b.getX() - b.getWidth() / 2, b.getY(),
					null);
		}
	}

	/** �������� */
	public void paintFlyingObjects(Graphics g) {
		for (int i = 0; i < flyings.length; i++) {
			FlyingObject f = flyings[i];
			g.drawImage(f.getImage(), f.getX(), f.getY(), null);
		}
	}
	
	/** �鿴道具 */
	public void paintProp(Graphics g) {
		if (prop != null) {
			g.drawImage(prop.getImage(), prop.getX(), prop.getY(), null);
		}
	}

	/** ������ */
	public void paintScore(Graphics g) {
		int x = 10; // x����
		int y = 25; // y����
		Font font = new Font(Font.SANS_SERIF, Font.BOLD, 22); // ����
		g.setColor(new Color(0xFF0000));
		g.setFont(font); // ��������
		g.drawString("SCORE:" + score, x, y); // ������
		y=y+20; // y������20
		g.drawString("LIFE:" + hero.getLife(), x, y); // ����
	}

	/** ����Ϸ״̬ */
	public void paintState(Graphics g) {
		switch (state) {
		case START: // ����״̬
			g.drawImage(start, 0, 0, null);
			// 绘制难度选择按钮
			int buttonWidth = 120;
			int buttonHeight = 50;
			int centerX = (WIDTH - buttonWidth) / 2;
			int startY = HEIGHT / 2 - 80;
			
			// 简单难度按钮
			g.setColor(Color.WHITE);
			g.fillRect(centerX, startY, buttonWidth, buttonHeight);
			g.setColor(Color.BLACK);
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
			g.drawString("Easy", centerX + 40, startY + 30);
			
			// 中等难度按钮
			startY += 70;
			g.setColor(Color.WHITE);
			g.fillRect(centerX, startY, buttonWidth, buttonHeight);
			g.setColor(Color.BLACK);
			g.drawString("Medium", centerX + 25, startY + 30);
			
			// 困难难度按钮
			startY += 70;
			g.setColor(Color.WHITE);
			g.fillRect(centerX, startY, buttonWidth, buttonHeight);
			g.setColor(Color.BLACK);
			g.drawString("Hard", centerX + 40, startY + 30);
			break;
		case PAUSE: // ��ͣ״̬
			g.drawImage(pause, 0, 0, null);
			break;
		case GAME_OVER: // ��Ϸ��ֹ״̬
			g.drawImage(gameover, 0, 0, null);
			break;
		}
	}

	public static void main(String[] args) {
		JFrame frame = new JFrame("Fly");
		ShootGame game = new ShootGame(); // ������
		frame.add(game); // ��������ӵ�JFrame��
		frame.setSize(WIDTH, HEIGHT); // ���ô�С
		frame.setAlwaysOnTop(true); // ��������������
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Ĭ�Ϲرղ���
		frame.setIconImage(new ImageIcon("images/icon.jpg").getImage()); // ���ô����ͼ��
		frame.setLocationRelativeTo(null); // ���ô����ʼλ��
		frame.setVisible(true); // �������paint

		game.action(); // ����ִ��
	}

	/** ����ִ�д��� */
	public void action() {
		// �������¼�
		MouseAdapter l = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) { // ����ƶ�
				if (state == RUNNING) { // ����״̬���ƶ�Ӣ�ۻ�--�����λ��
					int x = e.getX();
					int y = e.getY();
					hero.moveTo(x, y);
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) { // ������
				if (state == PAUSE) { // ��ͣ״̬������
					state = RUNNING;
				}
			}

			@Override
			public void mouseExited(MouseEvent e) { // ����˫��
				if (state == RUNNING) { // ��Ϸδ��������������Ϊ��ͣ
					state = PAUSE;
				}
			}

			@Override
			public void mouseClicked(MouseEvent e) { // �����
				switch (state) {
				case START:
					// 检查是否点击了难度按钮
					int x = e.getX();
					int y = e.getY();
					if (selectDifficulty(x, y)) {
						state = RUNNING; // ����״̬������
						gameStartTime = System.currentTimeMillis(); // 记录游戏开始时间
						lastPropTime = System.currentTimeMillis(); // 初始化道具出现时间
					}
					break;
				case GAME_OVER: // ��Ϸ�����������ֳ�
					flyings = new FlyingObject[0]; // ��շ�����
					bullets = new Bullet[0]; // ����ӵ�
					hero = new Hero(); // ���´���Ӣ�ۻ�
					score = 0; // ��ճɼ�
					state = START; // ״̬����Ϊ����
					break;
				}
			}
		};
		this.addMouseListener(l); // �������������
		this.addMouseMotionListener(l); // ������껬������

		timer = new Timer(); // �����̿���
		timer.schedule(new TimerTask() {
			@Override
			public void run() {
				if (state == RUNNING) { // ����״̬
					enterAction(); // �������볡
					stepAction(); // ��һ��
					shootAction(); // Ӣ�ۻ����
					bangAction(); // �ӵ��������
					outOfBoundsAction(); // ɾ��Խ������Ｐ�ӵ�
					checkGameOverAction(); // �����Ϸ����
					checkPropAppear(); // 检查道具是否该出现
					checkPropCollision(); // 检查是否捡到道具
					checkGameDuration(); // 检查游戏时间是否超过限制
				}
				repaint(); // �ػ棬����paint()����
			}

		}, intervel, intervel);
	}
	
	/** 选择难度 */
	private boolean selectDifficulty(int x, int y) {
		int buttonWidth = 120;
		int buttonHeight = 50;
		int centerX = (WIDTH - buttonWidth) / 2;
		int startY = HEIGHT / 2 - 80;
		
		// 简单难度按钮
		if (x >= centerX && x <= centerX + buttonWidth &&
			y >= startY && y <= startY + buttonHeight) {
			difficulty = EASY;
			enemySpeedMultiplier = 1.0;
			return true;
		}
		// 中等难度按钮
		startY += 70;
		if (x >= centerX && x <= centerX + buttonWidth &&
			y >= startY && y <= startY + buttonHeight) {
			difficulty = MEDIUM;
			enemySpeedMultiplier = 1.5;
			return true;
		}
		// 困难难度按钮
		startY += 70;
		if (x >= centerX && x <= centerX + buttonWidth &&
			y >= startY && y <= startY + buttonHeight) {
			difficulty = HARD;
			enemySpeedMultiplier = 2.0;
			return true;
		}
		return false;
	}

	int flyEnteredIndex = 0; // �������볡����

	/** �������볡 */
	public void enterAction() {
		flyEnteredIndex++;
		if (flyEnteredIndex % 40 == 0) { // 400��������һ��������--10*40
			FlyingObject obj = nextOne(); // �������һ��������
			// 根据难度调整敌人速度
			if (obj instanceof Airplane) {
				Airplane airplane = (Airplane) obj;
				airplane.setSpeed((int) (airplane.getSpeed() * enemySpeedMultiplier));
			} else if (obj instanceof Bee) {
				Bee bee = (Bee) obj;
				bee.setYSpeed((int) (bee.getYSpeed() * enemySpeedMultiplier));
			}
			flyings = Arrays.copyOf(flyings, flyings.length + 1);
			flyings[flyings.length - 1] = obj;
		}
	}

	/** ��һ�� */
	public void stepAction() {
		for (int i = 0; i < flyings.length; i++) { // ��������һ��
			FlyingObject f = flyings[i];
			f.step();
		}

		for (int i = 0; i < bullets.length; i++) { // �ӵ���һ��
			Bullet b = bullets[i];
			b.step();
		}
		hero.step(); // Ӣ�ۻ���һ��
	}

	/** ��������һ�� */
	public void flyingStepAction() {
		for (int i = 0; i < flyings.length; i++) {
			FlyingObject f = flyings[i];
			f.step();
		}
	}

	int shootIndex = 0; // �������

	/** ��� */
	public void shootAction() {
		shootIndex++;
		if (shootIndex % 30 == 0) { // 300���뷢һ��
			Bullet[] bs = hero.shoot(); // Ӣ�۴���ӵ�
			bullets = Arrays.copyOf(bullets, bullets.length + bs.length); // ����
			System.arraycopy(bs, 0, bullets, bullets.length - bs.length,
					bs.length); // ׷������
		}
	}
	
	/** 检查道具是否该出现 */
	private void checkPropAppear() {
		if (prop == null && System.currentTimeMillis() - lastPropTime >= PROP_INTERVAL) {
			prop = new Prop();
			lastPropTime = System.currentTimeMillis();
		}
	}
	
	/** 检查是否捡到道具 */
	private void checkPropCollision() {
		if (prop != null && hero.hit(prop)) {
			// 清除所有敌人
			flyings = new FlyingObject[0];
			prop = null;
		}
	}

	/** �ӵ����������ײ��� */
	public void bangAction() {
		for (int i = 0; i < bullets.length; i++) { // ���������ӵ�
			Bullet b = bullets[i];
			bang(b); // �ӵ��ͷ�����֮�����ײ���
		}
	}

	/** ɾ��Խ������Ｐ�ӵ� */
	public void outOfBoundsAction() {
		int index = 0; // ����
		FlyingObject[] flyingLives = new FlyingObject[flyings.length]; // ���ŵķ�����
		for (int i = 0; i < flyings.length; i++) {
			FlyingObject f = flyings[i];
			if (!f.outOfBounds()) {
				flyingLives[index++] = f; // ��Խ�������
			}
		}
		flyings = Arrays.copyOf(flyingLives, index); // ����Խ��ķ����ﶼ����

		index = 0; // ��������Ϊ0
		Bullet[] bulletLives = new Bullet[bullets.length];
		for (int i = 0; i < bullets.length; i++) {
			Bullet b = bullets[i];
			if (!b.outOfBounds()) {
				bulletLives[index++] = b;
			}
		}
		bullets = Arrays.copyOf(bulletLives, index); // ����Խ����ӵ�����
		
		// 检查道具是否超出边界
		if (prop != null && prop.outOfBounds()) {
			prop = null;
		}
	}

	/** �����Ϸ���� */
	public void checkGameOverAction() {
		if (isGameOver()==true) {
			state = GAME_OVER; // �ı�״̬
		}
	}
	
	/** 检查游戏时间是否超过限制 */
	private void checkGameDuration() {
		if (System.currentTimeMillis() - gameStartTime >= GAME_DURATION) {
			state = GAME_OVER;
		}
	}

	/** �����Ϸ�Ƿ���� */
	public boolean isGameOver() {
		
		for (int i = 0; i < flyings.length; i++) {
			int index = -1;
			FlyingObject obj = flyings[i];
			if (hero.hit(obj)) { // ���Ӣ�ۻ���������Ƿ���ײ
				hero.subtractLife(); // ����
				hero.setDoubleFire(0); // ˫���������
				index = i; // ��¼���ϵķ���������
			}
			if (index != -1) {
				FlyingObject t = flyings[index];
				flyings[index] = flyings[flyings.length - 1];
				flyings[flyings.length - 1] = t; // ���ϵ������һ�������ｻ��

				flyings = Arrays.copyOf(flyings, flyings.length - 1); // ɾ�����ϵķ�����
			}
		}
		
		return hero.getLife() <= 0;
	}

	/** �ӵ��ͷ�����֮�����ײ��� */
	public void bang(Bullet bullet) {
		int index = -1; // ���еķ���������
		for (int i = 0; i < flyings.length; i++) {
			FlyingObject obj = flyings[i];
			if (obj.shootBy(bullet)) { // �ж��Ƿ����
				index = i; // ��¼�����еķ����������
				break;
			}
		}
		if (index != -1) { // �л��еķ�����
			FlyingObject one = flyings[index]; // ��¼�����еķ�����

			FlyingObject temp = flyings[index]; // �����еķ����������һ�������ｻ��
			flyings[index] = flyings[flyings.length - 1];
			flyings[flyings.length - 1] = temp;

			flyings = Arrays.copyOf(flyings, flyings.length - 1); // ɾ�����һ��������(�������е�)

			// ���one������(���˼ӷ֣�������ȡ)
			if (one instanceof Enemy) { // ������ͣ��ǵ��ˣ���ӷ�
				Enemy e = (Enemy) one; // ǿ������ת��
				score += e.getScore(); // �ӷ�
			} else { // ��Ϊ���������ý���
				Award a = (Award) one;
				int type = a.getType(); // ��ȡ��������
				switch (type) {
				case Award.DOUBLE_FIRE:
					hero.addDoubleFire(); // ����˫������
					break;
				case Award.LIFE:
					hero.addLife(); // ���ü���
					break;
				}
			}
		}
	}

	/**
	 * ������ɷ�����
	 * 
	 * @return ���������
	 */
	public static FlyingObject nextOne() {
		Random random = new Random();
		int type = random.nextInt(20); // [0,20)
		if (type < 4) {
			return new Bee();
		} else {
			return new Airplane();
		}
	}

}
