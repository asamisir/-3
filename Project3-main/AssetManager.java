package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class AssetManager {
    // Текстуры
    public static Texture background;
    public static Texture blackoutFull;
    public static Texture blackoutMiddle;
    public static Texture blackoutTop;
    public static Texture bulletTexture;
    public static Texture buttonBackgroundLong;
    public static Texture buttonBackgroundShort;
    public static Texture lifeTexture;
    public static Texture pauseIcon;
    public static Texture shipTexture;
    public static Texture alienTexture;

    // Звуки
    public static Music backgroundMusic;
    public static Sound destroySound;
    public static Sound shootSound;

    // Шрифт
    public static BitmapFont font;

    public static void load() {
        // Текстуры
        background = new Texture("textures/background.png");
        blackoutFull = new Texture("textures/blackout_full.png");
        blackoutMiddle = new Texture("textures/blackout_middle.png");
        blackoutTop = new Texture("textures/blackout_top.png");
        bulletTexture = new Texture("textures/bullet.png");
        buttonBackgroundLong = new Texture("textures/button_background_long.png");
        buttonBackgroundShort = new Texture("textures/button_background_short.png");
        lifeTexture = new Texture("textures/life.png");
        pauseIcon = new Texture("textures/pause_icon.png");
        shipTexture = new Texture("textures/ship.png");
        alienTexture = new Texture("textures/trash.png");

        // Звуки - ВАЖНО: правильные расширения!
        // Фоновая музыка (.mp3)
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("sounds/background_music.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.5f);

        // Короткие звуки - должны быть .wav или .ogg (НЕ .mp3!)
        destroySound = Gdx.audio.newSound(Gdx.files.internal("sounds/destroy.wav"));
        shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.wav"));

        // Шрифт
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Montserrat-Bold.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24;
        font = generator.generateFont(parameter);
        generator.dispose();
    }

    public static void dispose() {
        // Текстуры
        background.dispose();
        blackoutFull.dispose();
        blackoutMiddle.dispose();
        blackoutTop.dispose();
        bulletTexture.dispose();
        buttonBackgroundLong.dispose();
        buttonBackgroundShort.dispose();
        lifeTexture.dispose();
        pauseIcon.dispose();
        shipTexture.dispose();
        alienTexture.dispose();

        // Звуки
        if (backgroundMusic != null) backgroundMusic.dispose();
        if (destroySound != null) destroySound.dispose();
        if (shootSound != null) shootSound.dispose();

        // Шрифт
        font.dispose();
    }
}