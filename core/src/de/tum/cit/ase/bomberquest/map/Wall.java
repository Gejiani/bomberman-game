package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.*;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import de.tum.cit.ase.bomberquest.texture.Textures;

/**
 * Abstract wall class defining common properties for destructible and indestructible walls.
 */

public class Wall extends GameObject{
    private final boolean destructible;
    protected boolean destroyed = false;
    protected Body body;
    private GameMap map;

    /**
     * Create a Box2D body for the wall.
     * @param world and
     * @param destructible The Box2D world to add the body to.
     */
    public Wall(World world, GameMap map, float x, float y, boolean destructible) {
        super(x, y);
        this.destructible = destructible;
        createHitWall(world);
        this.map = map;
    }

    /**
     * Creates a physical body in the Box2D world to represent a wall. This method defines the wall's physical properties,
     * position, and interaction behavior within the physics simulation.
     * @param world The Box2D world where the wall's physical body will be created.
     */
    public void createHitWall(World world){
        //Creates the physical body definition for Box2D
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(x,y);
        body = world.createBody(bodyDef);

        //Define the shape of the wall
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(0.5f, 0.5f);

        //Define the material properties of the wall
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = false;
        fixtureDef.density = 0.0f;
        fixtureDef.friction = 0.3f;
        body.createFixture(fixtureDef);

        //Releasing shape resources
        shape.dispose();
        body.setUserData(this);
    }

    public boolean isDestructible(){
        return destructible;
    }

    public boolean isDestroyed() {
        return destroyed;
    }


    @Override
    public TextureRegion getCurrentAppearance() {
        if(destructible){
            return Textures.DESTRUCTIBLEWALL;
        }else {
            return Textures.INDESTRUCTIBLEWALL;
        }
    }
}
