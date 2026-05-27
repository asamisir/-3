package com.mygdx.game;

public class Constants {
    // World
    public static final float WORLD_WIDTH = 16f;
    public static final float WORLD_HEIGHT = 24f;
    public static final float GRAVITY = -4.0f;

    // Camera
    public static final float CAMERA_WIDTH = 16f;
    public static final float CAMERA_HEIGHT = 24f;

    // Ship
    public static final float SHIP_SIZE = 1.2f;
    public static final float SHIP_SPEED = 10.0f;
    public static final float SHIP_START_X = WORLD_WIDTH / 2;
    public static final float SHIP_START_Y = 2.0f;
    public static final int STARTING_LIVES = 3;

    // Bullet
    public static final float BULLET_SIZE = 0.25f;
    public static final float BULLET_SPEED = 14.0f;
    public static final float SHOT_DELAY = 0.2f;

    // Alien
    public static final float ALIEN_SIZE = 0.9f;
    public static final float ALIEN_BASE_SPEED = 2.5f;
    public static final float ALIEN_SPEED_MULTIPLIER = 0.04f;
    public static final int ALIEN_ROWS = 3;
    public static final int ALIEN_COLS = 8;
    public static final float ALIEN_START_Y = 18.0f;
    public static final float ALIEN_SPACING = 1.4f;
    public static final float ALIEN_DROP_STEP = 0.25f;      // Шаг опускания вниз
    public static final float ALIEN_DROP_DELAY = 0.4f;      // Задержка между опусканиями

    // Physics
    public static final float TIME_STEP = 1/60f;
    public static final int VELOCITY_ITERATIONS = 8;
    public static final int POSITION_ITERATIONS = 3;

    // Box2D Categories
    public static final short CATEGORY_SHIP = 0x0001;
    public static final short CATEGORY_ALIEN = 0x0002;
    public static final short CATEGORY_BULLET = 0x0004;
    public static final short CATEGORY_WALL = 0x0008;

    // Game states
    public static final int STATE_RUNNING = 0;
    public static final int STATE_PAUSED = 1;
    public static final int STATE_GAME_OVER = 2;
    public static final int STATE_WIN = 3;
}