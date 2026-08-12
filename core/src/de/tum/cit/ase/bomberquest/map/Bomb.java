package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import de.tum.cit.ase.bomberquest.audio.MusicTrack;
import de.tum.cit.ase.bomberquest.screen.GameScreen;
import de.tum.cit.ase.bomberquest.texture.Animations;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import de.tum.cit.ase.bomberquest.texture.Textures;

import java.util.Iterator;
import java.util.List;

/**
 * Bomb class handling explosion mechanics and collision detection.
 * Manages blast radius, timer and destruction of walls/entities.
 */

public class Bomb extends GameObject{
    private boolean exploded;
    //Whether the explosion is complete
    //private boolean finishExploded;
    private float timeRemaining;
    //ensure that the fuse time is 3 second;
    private static final float Fuse_Time = 3f;
    private GameMap gameMap;
    private World world;
    private static int concurrentBombs = 1;
    private static int blastRadius = 1;
    protected static final int MAX_BOMB_LIMIT = 8;
    protected static final int MAX_BOMB_BLAST_RADIUS = 8;
    private float explorationTime = 0;
    private static final float DURATION_EXPLOSION = 1.0f;
    private boolean finished = false;


    public Bomb(World world,float x, float y, GameMap gameMap) {
        super(x, y);
        this.exploded = false;
        this.timeRemaining = Fuse_Time;
        this.gameMap = gameMap;
        //Creates the physical body definition for Box2D
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(this.x, this.y);
        this.body = world.createBody(bodyDef);

        //Define the shape of the bomb
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(0.5f, 0.5f);

        //Define the material properties of the bomb
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;//Because bomb don't usually affect player movement
        this.body.createFixture(fixtureDef);

        //Releasing shape resources
        shape.dispose();

        body.setUserData(this);
    }

    /**
     * Update the status of the bomb, mainly for countdown operation, set to explode when the countdown is over
     * @param deltaTime The time elapsed since the last frame, typically provided by the game loop,
     *                  used to update the bomb's state in real time.
     */
    public void update(float deltaTime){
        if(!exploded){
            timeRemaining -= deltaTime;
            if(timeRemaining <=0){
                exploded = true;
            }
        }else{
            explorationTime += deltaTime;
            if(explorationTime >= DURATION_EXPLOSION){
                finished = true;
            }
        }
    }

    /**
     * Confirmation of the texture of the bomb after and before the explosion
     * @return
     */
    @Override
    public TextureRegion getCurrentAppearance() {
        if(exploded){
            return Textures.EXPLOSIONCENTER;
        }else {
            return Textures.BOMB;
        }
    }

    /**
     * Processes the effects of a bomb explosion at a specific target location and determines whether the explosion
     * can continue to propagate in the current direction. The method interacts with destructible walls,
     * indestructible walls, and enemies, and handles their destruction or removal accordingly.
     * @param targetX The X-coordinate of the target location (Box2D coordinate).
     * @param targetY The Y-coordinate of the target location (Box2D coordinate).
     * @param destructibleWalls A list of destructible walls in the game, which can be destroyed by the explosion.
     * @param indestructibleWalls A list of indestructible walls in the game, which block the explosion's propagation.
     * @param enemies A list of enemies in the game, which can be eliminated by the explosion.
     * @param player A player in the game, which can be eliminated by the explosion.
     * @return `true` if the explosion can continue to propagate beyond this location;
     *         `false` if the explosion encounters an obstacle (wall or enemy) and stops propagation.
     */

    public boolean destroyDirection(float targetX, float targetY, List<DestructibleWall> destructibleWalls,
                                    List<IndestructibleWall>indestructibleWalls, List<Enemy> enemies, Player player){
        //check the indestructible wall and block the blast
        for (int i = 0; i < indestructibleWalls.size(); i++) {
            IndestructibleWall indestructibleWall = indestructibleWalls.get(i);
            if(Math.abs(indestructibleWall.getX() - targetX) <= 0.5f && Math.abs(indestructibleWall.getY() - targetY) <= 0.5f){
                return false;
            }
        }

        for (int i = destructibleWalls.size() -1; i >= 0; i--) {
            DestructibleWall destructibleWall = destructibleWalls.get(i);
            if(Math.abs(destructibleWall.getX() - targetX) <= 0.5f && Math.abs(destructibleWall.getY() - targetY) <= 0.5f){
                destructibleWall.destroy();
//                destructibleWalls.remove(destructibleWall);
                return false;
            }
        }

        for (int i = enemies.size() -1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if(Math.abs(enemy.getX() - targetX) <= 0.5f && Math.abs(enemy.getY() - targetY) <= 0.5f){
                enemy.dieEnemy();
                enemies.remove(enemy);
                return false;
            }
        }
        if(Math.abs(player.getX()-targetX) <= 0.5f && Math.abs(player.getY() - targetY) <= 0.5f){
            player.die();
            return false;
        }
        return true;
    }


   /**
    * Handles the explosion behavior of a bomb when it detonates. This method propagates the explosion in four
    * cardinal directions (up, down, right, left) based on the bomb's blast radius. It interacts with the game
    * objects in its path, such as destructible walls, indestructible walls, and enemies.
     */
    public void explosion(){
        if(exploded){
            MusicTrack.EXPLOSION.reset();
            MusicTrack.EXPLOSION.play();
            int radius = this.getBlastRadius();
            List<IndestructibleWall> indestructibleWalls = gameMap.getIndestructibleWalls();
            List<DestructibleWall> destructibleWalls = gameMap.getDestructibleWalls();
            List<Enemy> enemies = gameMap.getEnemies();
            Player player = gameMap.getPlayer();

            //center
            if (Math.abs(player.getX() - this.getX()) <= 0.5f && Math.abs(player.getY() - this.getY()) <= 0.5f) {
                player.die();
            }

            for (int i = enemies.size() -1; i >= 0; i--) {
                Enemy enemy = enemies.get(i);
                if(Math.abs(enemy.getX() - this.getX()) <= 0.5f && Math.abs(enemy.getY() - this.getY())<= 0.5f){
                    enemy.dieEnemy();
                    enemies.remove(enemy);
                }
            }

            //up
            for (int i = 1; i <= radius; i++) {
                float targetY = this.getY() + i;
                if(!destroyDirection(getX(),targetY, destructibleWalls, indestructibleWalls, enemies, player)){
                    break;
                }
            }
            //down
            for (int i = 1; i <= radius; i++) {
                float targetY = this.getY() - i;
                if(!destroyDirection(getX(),targetY, destructibleWalls, indestructibleWalls, enemies, player)){
                    break;
                }
            }

            //right
            for (int i = 1; i <= radius; i++) {
                float targetX = this.getX() + i;
                if(!destroyDirection(targetX,getY(), destructibleWalls, indestructibleWalls, enemies, player)){
                    break;
                }
            }

            //left
            for (int i = 1; i <= radius; i++) {
                float targetX = this.getX() - i;
                if(!destroyDirection(targetX,getY(), destructibleWalls, indestructibleWalls, enemies, player)){
                    break;
                }
            }
        }
    }

    public boolean isExploded() {
        return exploded;
    }

    public void setExploded(boolean exploded) {
        this.exploded = exploded;
    }

    public static int getBlastRadius() {
        return blastRadius;
    }

    public static void setBlastRadius(int newBlastRadius) {
        blastRadius = newBlastRadius;
    }

    public float getTimeRemaining() {
        return timeRemaining;
    }

    public void setTimeRemaining(float timeRemaining) {
        this.timeRemaining = timeRemaining;
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    public void setGameMap(GameMap gameMap) {
        this.gameMap = gameMap;
    }

    public World getWorld() {
        return world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public static int getConcurrentBombs() {
        return concurrentBombs;
    }

    public static void setConcurrentBombs(int newConcurrentBombs) {
        concurrentBombs = newConcurrentBombs;
    }

    public boolean isFinished() {
        return finished;
    }

    /**
     * Resets the bomb-related attributes to their default values.
     * This method is typically used to reinitialize the player's bomb capabilities
     * when restarting the game or resetting the game state.
     */
    public static void resetBombs(){
        setConcurrentBombs(1);
        setBlastRadius(1);
    }

}
