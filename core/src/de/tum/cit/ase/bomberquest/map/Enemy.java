package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import de.tum.cit.ase.bomberquest.audio.MusicTrack;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.ase.bomberquest.texture.Animations;

/**
 * Represents the enemy character in the game.
 * The enemy has a hitbox, so it can collide with other objects in the game.
 * Enemy class with AI movement and collision detection.
 * Implements pathfinding when near player and random movement otherwise.
 */

public class Enemy implements Drawable {
    /** Total time elapsed since the game started. We use this for calculating the player movement and animating it. */
    private float elapsedTime;

    /** The Box2D hitbox of the enemy, used for position and collision detection. */
    private final Body hitbox;

    private GameMap map;



    public Enemy(World world,GameMap map, float x, float y) {
        this.hitbox = createHitEnemy(world, x, y);
        this.map = map;
    }
    /**
     * Creates a Box2D body for the enemy.
     * This is what the physics engine uses to move the enemy around and detect collisions with other bodies.
     * @param world The Box2D world to add the body to.
     * @param startX The initial X position.
     * @param startY The initial Y position.
     * @return The created body.
     */
    private Body createHitEnemy(World world, float startX, float startY) {
        // BodyDef is like a blueprint for the movement properties of the body.
        BodyDef bodyDef = new BodyDef();
        // Dynamic bodies are affected by forces and collisions.
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        // Set the initial position of the body.
        bodyDef.position.set(startX, startY);
        // Create the body in the world using the body definition.
        Body body = world.createBody(bodyDef);
        // Now we need to give the body a shape so the physics engine knows how to collide with it.
        // We'll use a circle shape for the enemy.
        CircleShape circle = new CircleShape();
        // Give the circle a radius of 0.3 tiles (the enemy is 0.6 tiles wide).
        circle.setRadius(0.3f);
        // Attach the shape to the body as a fixture.
        // Bodies can have multiple fixtures, but we only need one for the enemy.
        body.createFixture(circle,0.1f);
        // We're done with the shape, so we should dispose of it to free up memory.
        circle.dispose();
        // Set the enemy as the user data of the body so we can look up the enemy from the body later.
        body.setUserData(this);
        return body;
    }

    /**
     * Updates the enemy's movement logic every frame.
     * If the player is within a certain range, the enemy will move toward the player.
     * The movement is achieved by setting the linear velocity of the enemy's hitbox,
     * which is then processed by the physics engine to simulate movement in the game.
     *
     * @param frameTime The time elapsed since the last frame, used to update movement calculations.
     */
    public void tick(float frameTime) {
        this.elapsedTime += frameTime;

        Player player = map.getPlayer();

        float speed = 2f;

        float distanceX = player.getX() - this.getX();
        float distanceY = player.getY() - this.getY();
        float distance = (float) Math.sqrt(distanceX * distanceX + distanceY * distanceY);

        if(distance < 3f) {
            float toX = distanceX / distance;
            float toY = distanceY / distance;

            float xVelocity = toX * speed;
            float yVelocity = toY * speed;
            this.hitbox.setLinearVelocity(xVelocity, yVelocity);

        }else{
            float xVelocity = (float) Math.sin(this.elapsedTime) * 2;
            float yVelocity = (float) Math.cos(this.elapsedTime) * 2;
            this.hitbox.setLinearVelocity(xVelocity,yVelocity);
        }
    }



    @Override
    public TextureRegion getCurrentAppearance() {
        // Get the frame of the walk down animation that corresponds to the current time.
        return Animations.ENEMY_WALK_DOWN.getKeyFrame(this.elapsedTime, true);
    }

    @Override
    public float getX() {
        // The x-coordinate of the enemy is the x-coordinate of the hitbox (this can change every frame).
        return hitbox.getPosition().x;
    }

    @Override
    public float getY() {
        // The y-coordinate of the enemy is the y-coordinate of the hitbox (this can change every frame).
        return hitbox.getPosition().y;
    }

    public void dieEnemy(){
        MusicTrack.ENEMYDIE.reset();
        MusicTrack.ENEMYDIE.play();
        hitbox.getWorld().destroyBody(hitbox);
    }
}
