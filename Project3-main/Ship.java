package com.mygdx.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Ship {
    private Body body;
    private float x, y;
    private int lives;
    private float invincibilityTimer = 0;
    private boolean isInvincible = false;
    private float blinkTimer = 0;

    public Ship(World world, float x, float y) {
        this.x = x;
        this.y = y;
        this.lives = Constants.STARTING_LIVES;

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x, y);
        body = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(Constants.SHIP_SIZE / 2, Constants.SHIP_SIZE / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.restitution = 0.5f;
        fixtureDef.filter.categoryBits = Constants.CATEGORY_SHIP;
        fixtureDef.filter.maskBits = Constants.CATEGORY_WALL | Constants.CATEGORY_ALIEN;

        body.createFixture(fixtureDef);
        shape.dispose();

        body.setUserData(this);
    }

    public void update(float delta) {
        Vector2 pos = body.getPosition();
        x = pos.x;
        y = pos.y;

        if (isInvincible) {
            invincibilityTimer -= delta;
            blinkTimer += delta;
            if (invincibilityTimer <= 0) {
                isInvincible = false;
                blinkTimer = 0;
            }
        }

        if (x < Constants.SHIP_SIZE / 2) {
            body.setTransform(Constants.SHIP_SIZE / 2, y, 0);
            body.setLinearVelocity(0, body.getLinearVelocity().y);
        }
        if (x > Constants.WORLD_WIDTH - Constants.SHIP_SIZE / 2) {
            body.setTransform(Constants.WORLD_WIDTH - Constants.SHIP_SIZE / 2, y, 0);
            body.setLinearVelocity(0, body.getLinearVelocity().y);
        }
    }

    public void hit() {
        if (!isInvincible && lives > 0) {
            lives--;
            isInvincible = true;
            invincibilityTimer = 1.5f;
            blinkTimer = 0;
            // Звук удара по кораблю
            if (AssetManager.destroySound != null) {
                AssetManager.destroySound.play();
            }
        }
    }

    public boolean shouldDraw() {
        if (!isInvincible) return true;
        return (int)(blinkTimer / 0.1f) % 2 == 0;
    }

    public Bullet shoot() {
        // Звук выстрела
        if (AssetManager.shootSound != null) {
            AssetManager.shootSound.play();
        }
        return new Bullet(body.getWorld(), x, y + Constants.SHIP_SIZE / 2);
    }

    public void move(float impulse) {
        body.applyLinearImpulse(impulse, 0, x, y, true);
        Vector2 vel = body.getLinearVelocity();
        float cappedVelX = Math.min(Math.max(vel.x, -Constants.SHIP_SPEED), Constants.SHIP_SPEED);
        body.setLinearVelocity(cappedVelX, vel.y);
    }

    public void reset() {
        body.setTransform(Constants.SHIP_START_X, Constants.SHIP_START_Y, 0);
        body.setLinearVelocity(0, 0);
        lives = Constants.STARTING_LIVES;
        isInvincible = false;
        invincibilityTimer = 0;
        blinkTimer = 0;
    }

    public Body getBody() { return body; }
    public float getX() { return x; }
    public float getY() { return y; }
    public int getLives() { return lives; }
    public boolean isInvincible() { return isInvincible; }
    public boolean isAlive() { return lives > 0; }

    public void dispose() {
        if (body.getWorld() != null) {
            body.getWorld().destroyBody(body);
        }
    }
}