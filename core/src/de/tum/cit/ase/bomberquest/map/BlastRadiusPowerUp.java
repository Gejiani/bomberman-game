package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.physics.box2d.*;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.ase.bomberquest.texture.Textures;
/**
 * Power-up increasing bomb blast radius when collected.
 */
public class BlastRadiusPowerUp extends GameObject{

    private Body body;

    /**
     * A PowerUp is a special item that grants the player specific abilities.
     * It is placed at a fixed position and becomes available when the wall
     * covering it is destroyed.
     *
     * @param world The Box2D world to add the PowerUp's hitbox to.
     * @param x The X position of the PowerUp.
     * @param y The Y position of the PowerUp.
     */
    public BlastRadiusPowerUp(World world, float x, float y) {
        super(x,y);
        createHitBlastRadiusPowerUp(world);
    }

    /**
     * Create a Box2D body for the PowerUp.
     * @param world The Box2D world to add the body to.
     */
    private void createHitBlastRadiusPowerUp(World world) {
        // BodyDef is like a blueprint for the movement properties of the body.
        BodyDef bodyDef = new BodyDef();
        // Static bodies never move, but static bodies can collide with them.
        bodyDef.type = BodyDef.BodyType.StaticBody;
        // Set the initial position of the body.
        bodyDef.position.set(this.x, this.y);
        // Create the body in the world using the body definition.
        Body body = world.createBody(bodyDef);
        // Now we need to give the body a shape so the physics engine knows how to collide with it.
        // We'll use a polygon shape for the chest.
        PolygonShape box = new PolygonShape();
        // Make the polygon a square with a side length of 1 tile.
        box.setAsBox(0.5f, 0.5f);
        // Define the physical properties for the fixture (collision boundary).
        FixtureDef fixtureDef = new FixtureDef();
        // Attach the polygon shape to the fixture definition.
        fixtureDef.shape = box;
        // Specify that this fixture should act as a sensor, meaning it can detect collisions but does not block movement.
        fixtureDef.isSensor = true;
        fixtureDef.density = 1.0f;
        // Attach the shape to the body as a fixture.
        body.createFixture(fixtureDef);
        // We're done with the shape, so we should dispose of it to free up memory.
        box.dispose();
        // Set the chest as the user data of the body so we can look up the chest from the body later.
        body.setUserData(this);
    }

    @Override
    public TextureRegion getCurrentAppearance() {
      return Textures.BLASTRADIUSPOWERUP;
    }

    @Override
    public float getX() {
        return x;
    }

    @Override
    public float getY() {
        return y;
    }

    /**
     * Destroys the physical Body associated with this PowerUp in the Box2D world.
     *
     * This method ensures that the Body is properly removed from the physics simulation,
     * preventing memory leaks and unnecessary collision checks.
     * It sets the Body to null after destruction to avoid repeated calls on the same object.
     */
    public void destroy(){
        if(body != null){
            body.getWorld().destroyBody(body);
            body = null;
        }
    }
}
