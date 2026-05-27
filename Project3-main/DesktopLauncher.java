package com.mygdx.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {
	public static void main(String[] args) {
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		config.setTitle("Space Invaders - Samsung Innovation Campus");
		config.setWindowedMode(800, 600);
		config.setForegroundFPS(60);

		new Lwjgl3Application(new Game() {
			@Override
			public void create() {
				setScreen(new GameScreen());
			}
		}, config);
	}
}