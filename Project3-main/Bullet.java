package com.mygdx.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Bullet {
    private Body body;
    private boolean isActive = true;

    public Bullet(World world, float x, float y) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x, y);
        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(Constants.BULLET_SIZE / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.isSensor = true;
        fixtureDef.filter.categoryBits = Constants.CATEGORY_BULLET;
        fixtureDef.filter.maskBits = Constants.CATEGORY_ALIEN;

        body.createFixture(fixtureDef);
        shape.dispose();

        body.setLinearVelocity(0, Constants.BULLET_SPEED);
        body.setUserData(this);
    }

    public void update(float delta) {
        Vector2 pos = body.getPosition();
        if (pos.y > Constants.WORLD_HEIGHT || pos.y < 0) {
            isActive = false;
        }
    }

    public boolean isActive() { return isActive; }
    public Body getBody() { return body; }

    public void dispose() {
        if (body.getWorld() != null) {
            body.getWorld().destroyBody(body);
        }
    }
}