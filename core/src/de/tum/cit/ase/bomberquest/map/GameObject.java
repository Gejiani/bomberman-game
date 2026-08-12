package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.physics.box2d.Body;
import de.tum.cit.ase.bomberquest.texture.Drawable;

/**
 * Abstract base class for all game objects with position and physics body.
 */

public abstract class GameObject implements Drawable {
    protected final float x;
    protected final float y;
    Body body;

    public GameObject(float x, float y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public float getX() {
        if(body != null){
            return body.getPosition().x;
        }
        return x;
    }

    @Override
    public float getY() {
        if(body != null){
        return body.getPosition().y;
        }
        return y;
    }

}
