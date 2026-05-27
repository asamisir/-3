package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen implements Screen, ContactListener {
    private World world;
    private Box2DDebugRenderer debugRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;

    private Ship ship;
    private Array<Alien> aliens;
    private Array<Bullet> bullets;

    private Array<Bullet> bulletsToRemove;
    private Array<Alien> aliensToRemove;

    private float shootCooldown = 0;
    private int score = 0;
    private int gameState = Constants.STATE_RUNNING;
    private float accumulator = 0;
    private int totalAliensCount = 0;

    // Направление движения пришельцев (1 = вправо, -1 = влево)
    private float aliensDirection = 1;
    private float aliensCurrentSpeed = Constants.ALIEN_BASE_SPEED;

    // Для опускания пришельцев
    private float dropTimer = 0;
    private boolean needToDrop = false;

    private Sprite backgroundSprite;
    private Sprite blackoutTopSprite;
    private Sprite blackoutMiddleSprite;
    private Sprite blackoutFullSprite;
    private Sprite pauseIconSprite;
    private Array<Sprite> livesSprites;

    public GameScreen() {
        Box2D.init();
        world = new World(new Vector2(0, Constants.GRAVITY), true);
        world.setContactListener(this);

        camera = new OrthographicCamera();
        viewport = new FitViewport(Constants.CAMERA_WIDTH, Constants.CAMERA_HEIGHT, camera);
        camera.position.set(Constants.CAMERA_WIDTH / 2, Constants.CAMERA_HEIGHT / 2, 0);
        camera.update();

        batch = new SpriteBatch();
        debugRenderer = new Box2DDebugRenderer();

        AssetManager.load();

        createWalls();
        createUI();

        ship = new Ship(world, Constants.SHIP_START_X, Constants.SHIP_START_Y);
        aliens = new Array<>();
        bullets = new Array<>();
        bulletsToRemove = new Array<>();
        aliensToRemove = new Array<>();
        livesSprites = new Array<>();

        createAliens();
        totalAliensCount = aliens.size;

        if (AssetManager.backgroundMusic != null) {
            AssetManager.backgroundMusic.play();
        }
    }

    private void createWalls() {
        createWall(0, Constants.WORLD_HEIGHT / 2, 0.1f, Constants.WORLD_HEIGHT);
        createWall(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT / 2, 0.1f, Constants.WORLD_HEIGHT);
        createWall(Constants.WORLD_WIDTH / 2, Constants.WORLD_HEIGHT, Constants.WORLD_WIDTH, 0.1f);
        createWall(Constants.WORLD_WIDTH / 2, 0, Constants.WORLD_WIDTH, 0.1f);
    }

    private void createWall(float x, float y, float width, float height) {
        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.StaticBody;
        def.position.set(x, y);
        Body body = world.createBody(def);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(width / 2, height / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.filter.categoryBits = Constants.CATEGORY_WALL;
        body.createFixture(fixtureDef);

        shape.dispose();
    }

    private void createUI() {
        backgroundSprite = new Sprite(AssetManager.background);
        backgroundSprite.setSize(Constants.CAMERA_WIDTH, Constants.CAMERA_HEIGHT);
        backgroundSprite.setPosition(0, 0);

        blackoutTopSprite = new Sprite(AssetManager.blackoutTop);
        blackoutTopSprite.setSize(Constants.CAMERA_WIDTH, 2);
        blackoutTopSprite.setPosition(0, Constants.CAMERA_HEIGHT - 2);

        blackoutMiddleSprite = new Sprite(AssetManager.blackoutMiddle);
        blackoutMiddleSprite.setSize(Constants.CAMERA_WIDTH, 4);
        blackoutMiddleSprite.setPosition(0, Constants.CAMERA_HEIGHT / 2 - 2);

        blackoutFullSprite = new Sprite(AssetManager.blackoutFull);
        blackoutFullSprite.setSize(Constants.CAMERA_WIDTH, Constants.CAMERA_HEIGHT);
        blackoutFullSprite.setPosition(0, 0);

        pauseIconSprite = new Sprite(AssetManager.pauseIcon);
        pauseIconSprite.setSize(1.2f, 1.2f);
        pauseIconSprite.setPosition(Constants.CAMERA_WIDTH - 1.5f, Constants.CAMERA_HEIGHT - 1.5f);
    }

    private void createAliens() {
        float startX = (Constants.WORLD_WIDTH - (Constants.ALIEN_COLS - 1) * Constants.ALIEN_SPACING) / 2;
        for (int row = 0; row < Constants.ALIEN_ROWS; row++) {
            for (int col = 0; col < Constants.ALIEN_COLS; col++) {
                float x = startX + col * Constants.ALIEN_SPACING;
                float y = Constants.ALIEN_START_Y - row * Constants.ALIEN_SPACING;
                aliens.add(new Alien(world, x, y));
            }
        }
    }

    private void updateAliensSpeed() {
        int aliveCount = 0;
        for (Alien alien : aliens) {
            if (!alien.isDestroyed()) {
                aliveCount++;
            }
        }

        int destroyedCount = totalAliensCount - aliveCount;
        float speedMultiplier = 1.0f + destroyedCount * Constants.ALIEN_SPEED_MULTIPLIER;
        speedMultiplier = Math.min(speedMultiplier, 4.0f);
        aliensCurrentSpeed = Constants.ALIEN_BASE_SPEED * speedMultiplier;

        // Обновляем скорость всех живых пришельцев
        for (Alien alien : aliens) {
            if (!alien.isDestroyed()) {
                alien.setSpeed(aliensCurrentSpeed);
            }
        }
    }

    private void checkWinCondition() {
        int aliveCount = 0;
        for (Alien alien : aliens) {
            if (!alien.isDestroyed()) {
                aliveCount++;
            }
        }

        if (aliveCount == 0 && gameState == Constants.STATE_RUNNING) {
            gameState = Constants.STATE_WIN;
            if (AssetManager.backgroundMusic != null) {
                AssetManager.backgroundMusic.stop();
            }
        }
    }

    private void updateLivesUI() {
        livesSprites.clear();
        for (int i = 0; i < ship.getLives(); i++) {
            Sprite life = new Sprite(AssetManager.lifeTexture);
            life.setSize(0.7f, 0.7f);
            life.setPosition(0.3f + i * 0.8f, Constants.CAMERA_HEIGHT - 1.2f);
            livesSprites.add(life);
        }
    }

    private void handleInput(float delta) {
        if (gameState == Constants.STATE_RUNNING) {
            float impulse = 0;
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
                impulse = -Constants.SHIP_SPEED;
            } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
                impulse = Constants.SHIP_SPEED;
            }
            ship.move(impulse);

            if (shootCooldown <= 0 && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                bullets.add(ship.shoot());
                shootCooldown = Constants.SHOT_DELAY;
            } else {
                shootCooldown -= delta;
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
                gameState = Constants.STATE_PAUSED;
            }
        } else if (gameState == Constants.STATE_PAUSED) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
                gameState = Constants.STATE_RUNNING;
            }
        } else if (gameState == Constants.STATE_GAME_OVER || gameState == Constants.STATE_WIN) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                resetGame();
            }
        }
    }

    private void resetGame() {
        for (Bullet bullet : bullets) {
            if (bullet.getBody().getWorld() != null) {
                bullet.dispose();
            }
        }
        for (Alien alien : aliens) {
            if (alien.getBody().getWorld() != null) {
                alien.dispose();
            }
        }
        bullets.clear();
        aliens.clear();
        bulletsToRemove.clear();
        aliensToRemove.clear();

        ship.reset();
        createAliens();
        totalAliensCount = aliens.size;
        score = 0;
        gameState = Constants.STATE_RUNNING;
        shootCooldown = 0;
        aliensDirection = 1;
        aliensCurrentSpeed = Constants.ALIEN_BASE_SPEED;
        needToDrop = false;
        dropTimer = 0;
        updateLivesUI();

        if (AssetManager.backgroundMusic != null) {
            AssetManager.backgroundMusic.play();
        }
    }

    private void updateAliensMovement(float delta) {
        // Проверяем, нужно ли опуститься (достигли ли края)
        if (!needToDrop) {
            for (Alien alien : aliens) {
                if (alien.isDestroyed()) continue;

                float x = alien.getX();
                // Если кто-то достиг края
                if (x >= Constants.WORLD_WIDTH - Constants.ALIEN_SIZE / 2 - 0.1f) {
                    needToDrop = true;
                    aliensDirection = -1;  // Меняем направление
                    break;
                } else if (x <= Constants.ALIEN_SIZE / 2 + 0.1f) {
                    needToDrop = true;
                    aliensDirection = 1;   // Меняем направление
                    break;
                }
            }
        }

        // Если нужно опуститься
        if (needToDrop) {
            dropTimer += delta;
            if (dropTimer >= Constants.ALIEN_DROP_DELAY) {
                // Опускаем всех пришельцев
                for (Alien alien : aliens) {
                    if (!alien.isDestroyed()) {
                        alien.dropDown();
                        // Меняем направление движения
                        alien.setDirection(aliensDirection);
                        alien.setSpeed(aliensCurrentSpeed);
                    }
                }
                needToDrop = false;
                dropTimer = 0;
            }
        }

        // Обновляем направление для всех пришельцев (если не в процессе опускания)
        if (!needToDrop) {
            for (Alien alien : aliens) {
                if (!alien.isDestroyed()) {
                    if (alien.getDirection() != aliensDirection) {
                        alien.setDirection(aliensDirection);
                        alien.setSpeed(aliensCurrentSpeed);
                    }
                }
            }
        }
    }

    private void doPhysicsStep(float deltaTime) {
        float frameTime = Math.min(deltaTime, 0.25f);
        accumulator += frameTime;
        while (accumulator >= Constants.TIME_STEP) {
            world.step(Constants.TIME_STEP, Constants.VELOCITY_ITERATIONS, Constants.POSITION_ITERATIONS);
            accumulator -= Constants.TIME_STEP;
        }
    }

    @Override
    public void render(float delta) {
        doPhysicsStep(delta);
        handleInput(delta);

        if (gameState == Constants.STATE_RUNNING) {
            ship.update(delta);
            updateAliensMovement(delta);
            updateAliensSpeed();

            for (int i = bullets.size - 1; i >= 0; i--) {
                Bullet bullet = bullets.get(i);
                bullet.update(delta);
                if (!bullet.isActive()) {
                    bulletsToRemove.add(bullet);
                }
            }

            for (Alien alien : aliens) {
                alien.update(delta);
            }

            for (Bullet bullet : bulletsToRemove) {
                bullets.removeValue(bullet, true);
                bullet.dispose();
            }
            bulletsToRemove.clear();

            for (Alien alien : aliensToRemove) {
                aliens.removeValue(alien, true);
                alien.dispose();
            }
            aliensToRemove.clear();

            checkWinCondition();
        }

        updateLivesUI();

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        backgroundSprite.draw(batch);
        blackoutTopSprite.draw(batch);
        blackoutMiddleSprite.draw(batch);

        drawShip(batch);
        drawAliens(batch);
        drawBullets(batch);
        drawUI(batch);

        batch.end();
    }

    private void drawShip(SpriteBatch batch) {
        if (!ship.shouldDraw()) return;

        Sprite shipSprite = new Sprite(AssetManager.shipTexture);
        shipSprite.setSize(Constants.SHIP_SIZE, Constants.SHIP_SIZE);
        shipSprite.setPosition(ship.getX() - Constants.SHIP_SIZE / 2, ship.getY() - Constants.SHIP_SIZE / 2);
        shipSprite.draw(batch);
    }

    private void drawAliens(SpriteBatch batch) {
        for (Alien alien : aliens) {
            if (alien.isDestroyed()) continue;

            Sprite alienSprite = new Sprite(AssetManager.alienTexture);
            alienSprite.setSize(Constants.ALIEN_SIZE, Constants.ALIEN_SIZE);
            alienSprite.setPosition(alien.getX() - Constants.ALIEN_SIZE / 2, alien.getY() - Constants.ALIEN_SIZE / 2);
            alienSprite.draw(batch);
        }
    }

    private void drawBullets(SpriteBatch batch) {
        for (Bullet bullet : bullets) {
            Sprite bulletSprite = new Sprite(AssetManager.bulletTexture);
            bulletSprite.setSize(Constants.BULLET_SIZE, Constants.BULLET_SIZE);
            Vector2 pos = bullet.getBody().getPosition();
            bulletSprite.setPosition(pos.x - Constants.BULLET_SIZE / 2, pos.y - Constants.BULLET_SIZE / 2);
            bulletSprite.draw(batch);
        }
    }

    private void drawUI(SpriteBatch batch) {
        AssetManager.font.draw(batch, "Score: " + score, Constants.CAMERA_WIDTH - 4.5f, Constants.CAMERA_HEIGHT - 0.8f);

        for (Sprite life : livesSprites) {
            life.draw(batch);
        }

        pauseIconSprite.draw(batch);

        if (gameState == Constants.STATE_PAUSED) {
            blackoutFullSprite.draw(batch);
            AssetManager.font.draw(batch, "PAUSED", Constants.CAMERA_WIDTH / 2 - 1.5f, Constants.CAMERA_HEIGHT / 2);
            AssetManager.font.draw(batch, "Press P to resume", Constants.CAMERA_WIDTH / 2 - 2.8f, Constants.CAMERA_HEIGHT / 2 - 1);
        } else if (gameState == Constants.STATE_GAME_OVER) {
            blackoutFullSprite.draw(batch);
            AssetManager.font.draw(batch, "GAME OVER", Constants.CAMERA_WIDTH / 2 - 2.2f, Constants.CAMERA_HEIGHT / 2 + 0.5f);
            AssetManager.font.draw(batch, "Score: " + score, Constants.CAMERA_WIDTH / 2 - 1.8f, Constants.CAMERA_HEIGHT / 2 - 0.5f);
            AssetManager.font.draw(batch, "Press R to restart", Constants.CAMERA_WIDTH / 2 - 2.8f, Constants.CAMERA_HEIGHT / 2 - 1.5f);
        } else if (gameState == Constants.STATE_WIN) {
            blackoutFullSprite.draw(batch);
            AssetManager.font.draw(batch, "YOU WIN!", Constants.CAMERA_WIDTH / 2 - 1.8f, Constants.CAMERA_HEIGHT / 2 + 0.5f);
            AssetManager.font.draw(batch, "Final Score: " + score, Constants.CAMERA_WIDTH / 2 - 2.2f, Constants.CAMERA_HEIGHT / 2 - 0.5f);
            AssetManager.font.draw(batch, "Press R to play again", Constants.CAMERA_WIDTH / 2 - 3.0f, Constants.CAMERA_HEIGHT / 2 - 1.5f);
        }
    }

    // ========== ContactListener ==========

    @Override
    public void beginContact(Contact contact) {
        Fixture fixtureA = contact.getFixtureA();
        Fixture fixtureB = contact.getFixtureB();
        Body bodyA = fixtureA.getBody();
        Body bodyB = fixtureB.getBody();

        if (isBulletVsAlien(bodyA, bodyB)) {
            handleBulletAlienCollision(bodyA, bodyB);
        }

        if (isShipVsAlien(bodyA, bodyB)) {
            handleShipAlienCollision(bodyA, bodyB);
        }
    }

    private boolean isBulletVsAlien(Body a, Body b) {
        return (a.getUserData() instanceof Bullet && b.getUserData() instanceof Alien) ||
                (a.getUserData() instanceof Alien && b.getUserData() instanceof Bullet);
    }

    private boolean isShipVsAlien(Body a, Body b) {
        return (a.getUserData() instanceof Ship && b.getUserData() instanceof Alien) ||
                (a.getUserData() instanceof Alien && b.getUserData() instanceof Ship);
    }

    private void handleBulletAlienCollision(Body a, Body b) {
        Bullet bullet = null;
        Alien alien = null;

        if (a.getUserData() instanceof Bullet && b.getUserData() instanceof Alien) {
            bullet = (Bullet) a.getUserData();
            alien = (Alien) b.getUserData();
        } else {
            bullet = (Bullet) b.getUserData();
            alien = (Alien) a.getUserData();
        }

        if (!alien.isDestroyed()) {
            alien.destroy();
            score += 10;
            bulletsToRemove.add(bullet);
        }
    }

    private void handleShipAlienCollision(Body a, Body b) {
        Alien alien = null;
        if (a.getUserData() instanceof Alien) {
            alien = (Alien) a.getUserData();
        } else if (b.getUserData() instanceof Alien) {
            alien = (Alien) b.getUserData();
        }

        if (alien != null && !alien.isDestroyed()) {
            alien.destroy();
            aliensToRemove.add(alien);
        }

        ship.hit();

        if (!ship.isAlive()) {
            gameState = Constants.STATE_GAME_OVER;
            if (AssetManager.backgroundMusic != null) {
                AssetManager.backgroundMusic.stop();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void dispose() {
        world.dispose();
        debugRenderer.dispose();
        batch.dispose();
        AssetManager.dispose();
        ship.dispose();
        for (Alien alien : aliens) alien.dispose();
        for (Bullet bullet : bullets) bullet.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void endContact(Contact contact) {}
    @Override public void preSolve(Contact contact, Manifold oldManifold) {}
    @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
}