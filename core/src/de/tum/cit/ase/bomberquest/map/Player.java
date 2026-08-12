package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.*;
import de.tum.cit.ase.bomberquest.audio.MusicTrack;
import de.tum.cit.ase.bomberquest.texture.Animations;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import de.tum.cit.ase.bomberquest.texture.Textures;

import java.util.List;

/**
 * Player character class handling movement, bomb placement and power-up collection.
 * Manages player state including lives, speed and power-up effects.
 */
public class Player implements Drawable {
    
    /** Total time elapsed since the game started. We use this for calculating the player movement and animating it. */
    private float elapsedTime;
    
    /** The Box2D hitbox of the player, used for position and collision detection. */
    private final Body hitbox;

    private GameMap gameMap;

    private boolean isAlive = true;

    private float speed;

    private int heart;

    private static final int HEART_LIMIT = 5;

    private boolean cool = false;

    private float coolTimer = 0f;



    public Player(World world, GameMap gameMap, float x, float y) {
        this.hitbox = createHitbox(world, x, y);
        this.gameMap = gameMap;
        this.speed = 2;
        this.heart = 1;
    }
    
    /**
     * Creates a Box2D body for the player.
     * This is what the physics engine uses to move the player around and detect collisions with other bodies.
     * @param world The Box2D world to add the body to.
     * @param startX The initial X position.
     * @param startY The initial Y position.
     * @return The created body.
     */
    private Body createHitbox(World world, float startX, float startY) {
        // BodyDef is like a blueprint for the movement properties of the body.
        BodyDef bodyDef = new BodyDef();
        // Dynamic bodies are affected by forces and collisions.
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        // Set the initial position of the body.
        bodyDef.position.set(startX, startY);
        // Create the body in the world using the body definition.
        Body body = world.createBody(bodyDef);
        // Now we need to give the body a shape so the physics engine knows how to collide with it.
        // We'll use a circle shape for the player.
        CircleShape circle = new CircleShape();
        // Give the circle a radius of 0.3 tiles (the player is 0.6 tiles wide).
        circle.setRadius(0.3f);
        // Attach the shape to the body as a fixture.
        // Bodies can have multiple fixtures, but we only need one for the player.
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = circle;
        fixtureDef.density = 1.0f;
        fixtureDef.friction = 0.0f;
        fixtureDef.restitution = 0.0f;

        body.createFixture(fixtureDef);
//        body.createFixture(circle, 1.0f);

        // We're done with the shape, so we should dispose of it to free up memory.
        circle.dispose();
        // Set the player as the user data of the body so we can look up the player from the body later.
        body.setUserData(this);
        return body;
    }
    
    /**
     * Move the player around in a circle by updating the linear velocity of its hitbox every frame.
     * This doesn't actually move the player, but it tells the physics engine how the player should move next frame.
     * @param frameTime the time since the last frame.
     */
    public void tick(float frameTime) {
        if(!isAlive()){
            return;
        }
        this.elapsedTime += frameTime;
        // Make the player move in a circle with radius 2 tiles
        // You can change this to make the player move differently, e.g. in response to user input.
        // See Gdx.input.isKeyPressed() for keyboard input
//        float xVelocity = (float) Math.sin(this.elapsedTime) * 2;
//        float yVelocity = (float) Math.cos(this.elapsedTime) * 2;
        float xVelocity = 0;
        float yVelocity = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            xVelocity = -speed; // Move left
        }
        if(Gdx.input.isKeyPressed(Input.Keys.RIGHT)){
            xVelocity = speed; // Move right
        }
        if(Gdx.input.isKeyPressed(Input.Keys.UP)){
            yVelocity = speed; // Move up
        }
        if(Gdx.input.isKeyPressed(Input.Keys.DOWN)){
            yVelocity= -speed; // Move down
        }
        update(frameTime);
        this.hitbox.setLinearVelocity(xVelocity, yVelocity);


    }
    
    @Override
    public TextureRegion getCurrentAppearance() {
        // Determine the player's movement direction based on velocity.
        // Return the corresponding animation frame for the current movement direction:
            float xVelocity = this.hitbox.getLinearVelocity().x;
            float yVelocity = this.hitbox.getLinearVelocity().y;

            if (xVelocity < 0) {
                return Animations.CHARACTER_WALK_LEFT.getKeyFrame(elapsedTime, true);
            } else if (xVelocity > 0) {
                return Animations.CHARACTER_WALK_RIGHT.getKeyFrame(elapsedTime, true);
            } else if (yVelocity > 0) {
                return Animations.CHARACTER_WALK_UP.getKeyFrame(elapsedTime, true);
            } else {
                return Animations.CHARACTER_WALK_DOWN.getKeyFrame(elapsedTime, true);
            }
    }

    /**
     * Updates the cooldown timer for an action.
     *
     * This method is called periodically (typically in the game loop) to decrement the cooldown timer
     * if the `cool` flag is active. When `cool` is true, the `coolTimer` is reduced by the elapsed
     * `deltaTime`. If `coolTimer` reaches 0 or less, the cooldown ends, and the `cool` flag is reset to false.
     * @param deltaTime
     */
    public void update(float deltaTime){
        if(cool){
            coolTimer -= deltaTime;
            if(coolTimer <= 0){
                cool = false;
            }
        }
    }



    /**
     * Checks if the player is picking up any ConcurrentBombPowerUp on the map.
     * If the player picks up a ConcurrentBombPowerUp and the current bomb limit
     * is below the maximum allowed limit, the player's concurrent bomb capacity is increased.
     * The collected power-up is then removed from the map.
     */
    public void pickConcurrentBombPowerUp(){
        List<ConcurrentBombPowerUp> concurrentPowerUps = gameMap.getConcurrentBombPowerUps();
        for (int i = concurrentPowerUps.size()-1 ; i >= 0 ; i --) {
            ConcurrentBombPowerUp concurrentPowerUp = concurrentPowerUps.get(i);
            if(Math.abs(this.getX() - concurrentPowerUp.getX())<= 0.5f && Math.abs(this.getY() - concurrentPowerUp.getY()) <= 0.5f){
                MusicTrack.CONCUREENTPOWERUP.reset();
                MusicTrack.CONCUREENTPOWERUP.play();
                if(Bomb.getConcurrentBombs() < Bomb.MAX_BOMB_LIMIT) {
                   Bomb.setConcurrentBombs(Bomb.getConcurrentBombs() + 1);
               }
                gameMap.removeConcurrentBombPowerUp(concurrentPowerUp);
               concurrentPowerUp.destroy();
            }
        }
    }
    /**
     * Checks if the player is picking up any BlastRadiusPowerUp on the map.
     * If the player picks up a BlastRadiusPowerUp and the current blast radius
     * is below the maximum allowed limit, the player's bomb blast radius is increased.
     * The collected power-up is then removed from the map.
     */
    public void pickBlastRadiusPowerUP(){
        List<BlastRadiusPowerUp> blastRadiusPowerUps = gameMap.getBlastRadiusPowerUps();
        for(int i = blastRadiusPowerUps.size()-1 ; i >= 0 ; i--){
            BlastRadiusPowerUp blastRadiusPowerUp = blastRadiusPowerUps.get(i);
            if(Math.abs(this.getX() - blastRadiusPowerUp.getX()) <= 0.5f && Math.abs(this.getY() - blastRadiusPowerUp.getY())<=0.5f){
                MusicTrack.BLASTRADIUSPOWERUP.reset();
                MusicTrack.BLASTRADIUSPOWERUP.play();
                if(Bomb.getBlastRadius() < Bomb.MAX_BOMB_BLAST_RADIUS){
                    Bomb.setBlastRadius(Bomb.getBlastRadius()+1);
                }
                gameMap.removeBlastRadiusPowerUp(blastRadiusPowerUp);
                blastRadiusPowerUp.destroy();
            }
        }
    }
    /**
     * Checks if the player is picking up any FastPowerUp on the map.
     * If the player picks up a FastPowerUp, the player's movement speed is increased to 5.
     * The collected power-up is then removed from the map.
     */
    public void pickFastPowerUp(){
        List<FastPowerUp> fastPowerUps = gameMap.getFastPowerUps();
        for(int i = fastPowerUps.size()-1 ; i >= 0 ; i--){
            FastPowerUp fastPowerUp = fastPowerUps.get(i);
            if(Math.abs(this.getX() - fastPowerUp.getX()) <= 0.5f && Math.abs(this.getY() - fastPowerUp.getY()) <= 0.5f){
                MusicTrack.FASTPOWERUP.reset();
                MusicTrack.FASTPOWERUP.play();
                setSpeed(getSpeed() + 0.5f);
                gameMap.removeFastPowerUp(fastPowerUp);
                fastPowerUp.destroy();
            }
        }
    }

    /**
     * Picks up heart power-ups when the player is near and below the heart limit.
     * This method checks for heart power-ups on the game map that are within a close proximity
     * (0.5 units) to the player. If the player is near a heart power-up and their current
     * heart count is below the predefined limit (`HEART_LIMIT`), the heart power-up is collected.
     * Upon collection:
     * - The player's heart count is incremented by 1.
     * - The heart power-up is removed from the game map.
     * - The heart power-up object is destroyed.
     * This ensures players can gain additional hearts up to the set limit by interacting
     * with nearby heart power-ups.
     */
    public void pickHeartPowerUp(){
        List<HeartPowerUp> heartPowerUps = gameMap.getHeartPowerUps();
        for (int i = heartPowerUps.size()-1 ; i >= 0 ; i--) {
            HeartPowerUp heartPowerUp = heartPowerUps.get(i);
            if(Math.abs(this.getX() - heartPowerUp.getX()) <= 0.5f && Math.abs(this.getY() - heartPowerUp.getY()) <= 0.5f  && getHeart() < HEART_LIMIT){
                MusicTrack.HEARTPOWERUP.reset();
                MusicTrack.HEARTPOWERUP.play();
                setHeart(getHeart() + 1);
                gameMap.removeHeartPowerUp(heartPowerUp);
                heartPowerUp.destroy();
            }
        }
    }


    /**
     * Handles the player's death logic, including heart reduction and cooldown application.
     *
     * This method manages what happens when the player dies. If the `cool` flag is active
     * (indicating a cooldown period), the method exits early to prevent multiple triggers in a short time.
     * Otherwise, it reduces the player's hearts by 1 using `setHeart(getHeart() - 1)`.
     *
     * If the player's hearts reach 0, the player is marked as not alive by setting `setAlive(false)`.
     * If a hitbox exists, it is destroyed to remove the player's collision from the game world.
     *
     * Once executed, the method sets a cooldown period by enabling the `cool` flag and initializing
     * the `coolTimer` to 1 second, preventing immediate subsequent damage.
     *
     */
    public void die(){
        if(cool){
            return;
        }
        setHeart(getHeart()-1);
        if( getHeart() == 0){
            setAlive(false);
            if(hitbox != null) {
                hitbox.getWorld().destroyBody(hitbox);
            }
        }
        cool = true;
        coolTimer = 1.0f;
    }


    @Override
    public float getX() {
        // The x-coordinate of the player is the x-coordinate of the hitbox (this can change every frame).
        return hitbox.getPosition().x;
    }

    @Override
    public float getY() {
        // The y-coordinate of the player is the y-coordinate of the hitbox (this can change every frame).
        return hitbox.getPosition().y;

    }

    public Body getHitbox() {
        return hitbox;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }



    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }


    public int getHeart() {
        return heart;
    }

    public void setHeart(int heart) {
        if (heart < 0){
            this.heart = 0;
        }else{
            this.heart = heart;
        }
    }
}
