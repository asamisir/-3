package com.mygdx.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Alien {
    private Body body;
    private boolean isDestroyed = false;
    private float direction = 1;
    private float currentSpeed = Constants.ALIEN_BASE_SPEED;

    public Alien(World world, float x, float y) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x, y);
        body = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(Constants.ALIEN_SIZE / 2, Constants.ALIEN_SIZE / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.friction = 0.5f;
        fixtureDef.restitution = 0.3f;
        fixtureDef.filter.categoryBits = Constants.CATEGORY_ALIEN;
        fixtureDef.filter.maskBits = Constants.CATEGORY_SHIP | Constants.CATEGORY_BULLET | Constants.CATEGORY_WALL;

        body.createFixture(fixtureDef);
        shape.dispose();

        body.setGravityScale(0);
        body.setLinearVelocity(currentSpeed * direction, 0);
        body.setUserData(this);
    }

    public void update(float delta) {
        if (isDestroyed) return;

        Vector2 pos = body.getPosition();

        if (pos.x >= Constants.WORLD_WIDTH - Constants.ALIEN_SIZE / 2) {
            direction = -1;
            body.setLinearVelocity(currentSpeed * direction, 0);
        } else if (pos.x <= Constants.ALIEN_SIZE / 2) {
            direction = 1;
            body.setLinearVelocity(currentSpeed * direction, 0);
        }
    }

    public void destroy() {
        if (!isDestroyed) {
            isDestroyed = true;
            if (AssetManager.destroySound != null) {
                AssetManager.destroySound.play();
            }
        }
    }

    public void dropDown() {
        if (!isDestroyed) {
            body.setTransform(getX(), getY() - Constants.ALIEN_DROP_STEP, 0);
        }
    }

    public void setSpeed(float speed) {
        if (!isDestroyed) {
            currentSpeed = speed;
            float newVelocity = currentSpeed * (body.getLinearVelocity().x > 0 ? 1 : -1);
            body.setLinearVelocity(newVelocity, 0);
        }
    }

    public boolean isDestroyed() { return isDestroyed; }
    public Body getBody() { return body; }
    public float getX() { return body.getPosition().x; }
    public float getY() { return body.getPosition().y; }
    public float getDirection() { return direction; }
    public void setDirection(float dir) { this.direction = dir; }

    public void dispose() {
        if (body.getWorld() != null && !isDestroyed) {
            body.getWorld().destroyBody(body);
        }
    }
}