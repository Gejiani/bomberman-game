package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.*;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import de.tum.cit.ase.bomberquest.texture.Textures;

/**
 * Level entry point where player spawns.
 */
public class Entrance extends GameObject {
    private final Body body;

    /**
     * Create an entrance at the given position.
     * @param world The Box2D world to add the entrance.
     * @param x The X position.
     * @param y The Y position.
     * Create a Box2D body for the Entrance.
     * @param world The Box2D world to add the body to Entrance.
     */
    public Entrance(World world, float x, float y) {
        super(x, y);

        //Creates the physical body definition for Box2D
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(this.x, this.y);
        this.body = world.createBody(bodyDef);

        //Define the shape of the entrance
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(0.5f, 0.5f);

        //Define the material properties of the entrance
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;//Because entrances don't usually affect player movement
        this.body.createFixture(fixtureDef);

        //Releasing shape resources
        shape.dispose();

        body.setUserData(this);
    }

    @Override
    public TextureRegion getCurrentAppearance() {
        return Textures.ENTRANCE;
    }

    @Override
    public float getX() {
        return x;
    }

    @Override
    public float getY() {
        return y;
    }
}
