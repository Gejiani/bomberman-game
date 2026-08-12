package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import de.tum.cit.ase.bomberquest.BomberQuestGame;
import de.tum.cit.ase.bomberquest.audio.MusicTrack;
import de.tum.cit.ase.bomberquest.texture.Drawable;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * Core game map class managing all game objects, collisions and game state.
 * Handles map loading, object creation and game logic updates.
 */
public class GameMap {

    // A static block is executed once when the class is referenced for the first time.
    static {
        // Initialize the Box2D physics engine.
        com.badlogic.gdx.physics.box2d.Box2D.init();
    }

    // Box2D physics simulation parameters (you can experiment with these if you want, but they work well as they are)
    /**
     * The time step for the physics simulation.
     * This is the amount of time that the physics simulation advances by in each frame.
     * It is set to 1/refreshRate, where refreshRate is the refresh rate of the monitor, e.g., 1/60 for 60 Hz.
     */
    private static final float TIME_STEP = 1f / Gdx.graphics.getDisplayMode().refreshRate;
    /** The number of velocity iterations for the physics simulation. */
    private static final int VELOCITY_ITERATIONS = 6;
    /** The number of position iterations for the physics simulation. */
    private static final int POSITION_ITERATIONS = 2;
    /**
     * The accumulated time since the last physics step.
     * We use this to keep the physics simulation at a constant rate even if the frame rate is variable.
     */
    private float physicsTime = 0;

    /** The game, in case the map needs to access it. */
    private final BomberQuestGame game;
    /** The Box2D world for physics simulation. */
    private final World world;

    // Game objects
    private final Player player;


    private final Flowers[][] flowers;

    private final List<DestructibleWall> destructibleWalls = new ArrayList<>();
    //Store all DestructibleWall objects

    private final List<IndestructibleWall> indestructibleWalls = new ArrayList<>();
    //Store all IndestructibleWall objects

    private Entrance entrance;

    private Exit exit;

    private final List<Enemy> enemies = new ArrayList<>();

    private final List<BlastRadiusPowerUp> blastRadiusPowerUps = new ArrayList<>();

    private final List<ConcurrentBombPowerUp> concurrentBombPowerUps = new ArrayList<>();

    private List<Bomb> bombs = new ArrayList<>();

    private List<Bomb> enemyBombs = new ArrayList<>();

    private final List<Body> bodiesToDestroy = new ArrayList<>();

    private final List<FastPowerUp> fastPowerUps = new ArrayList<>();

    private final List<HeartPowerUp> heartPowerUps = new ArrayList<>();

    public GameMap(BomberQuestGame game) {
        this.game = game;
        this.world = new World(Vector2.Zero, true);
        // Create a player with initial position (1, 3)
        this.player = new Player(this.world, this, 1, 3);

        // Create flowers in a 21x21 grid
        this.flowers = new Flowers[21][21];
        for (int i = 0; i < flowers.length; i++) {
            for (int j = 0; j < flowers[i].length; j++) {
                this.flowers[i][j] = new Flowers(i, j);
            }
        }
    }


    public List<Body> getBodiesToDestroy() {
        return bodiesToDestroy;
    }

    /**
     * Removes a physics body at the specified coordinates. Used for dynamically removing walls
     * or other physical objects from the game.
     * This method creates a small AABB (Axis-Aligned Bounding Box) around the specified point
     * to query for fixtures, then removes any found physics body from the world.
     *
     * @param x The X coordinate where the physics body should be removed
     * @param y The Y coordinate where the physics body should be removed
     */

    public void removePhysicsBody(float x, float y) {
        world.QueryAABB(fixture -> {
            Body body = fixture.getBody();
            if (body != null) {
                world.destroyBody(body);
                return false;
            }
            return true;
        }, x - 0.1f, y - 0.1f, x + 0.1f, y + 0.1f);
    }

    /**
     * Updates the game state. This is called once per frame.
     * Every dynamic object in the game should update its state here.
     * @param frameTime the time that has passed since the last update
     */
    public void tick(float frameTime) {
        synchronized(world) {
            for (Body body : bodiesToDestroy) {
                if (body != null && body.getWorld() != null) {
                    // remove all fixtures
                    while (body.getFixtureList().size > 0) {
                        body.destroyFixture(body.getFixtureList().first());
                    }
                    world.destroyBody(body);
                }
            }
            bodiesToDestroy.clear();
        }

        this.player.tick(frameTime);

        for(Iterator<DestructibleWall> destructibleWallIterator = destructibleWalls.iterator(); destructibleWallIterator.hasNext();){
            DestructibleWall wall = destructibleWallIterator.next();
            if(wall.isDestroyed()) {
                if(wall.isHasConcurrentBombPowerUp()){
                    createConcurrentBombPowerUp(wall.getX(), wall.getY());
                }else if(wall.isHasBlastRadiusPowerUp()){
                    createBlastRadiusPowerUp(wall.getX(), wall.getY());
                }else if(wall.isHasFastPowerUp()){
                    createFastPowerUp(wall.getX(), wall.getY());
                }
                destructibleWallIterator.remove();
            }
        }
        playerCollideEnemy();
        this.player.pickConcurrentBombPowerUp();
        this.player.pickBlastRadiusPowerUP();
        this.player.pickFastPowerUp();
        this.player.pickHeartPowerUp();


        for (Enemy enemy : enemies) {
            enemy.tick(frameTime);
        }
        enemyRandomPlaceBomb();

        Iterator<Bomb> bombIterator = bombs.iterator();
        while (bombIterator.hasNext()) {
            Bomb bomb = bombIterator.next();
            bomb.update(frameTime);
            if(bomb.isExploded() && !bomb.isFinished()) {
                bomb.explosion();
            }
            if (bomb.isExploded() && bomb.isFinished()) {
                bombIterator.remove();
            }
        }

        Iterator<Bomb> enemyBombIterator = enemyBombs.iterator();
        while(enemyBombIterator.hasNext()){
            Bomb bomb = enemyBombIterator.next();
            bomb.update(frameTime);

            if(bomb.isExploded() && !bomb.isFinished()){
                bomb.explosion();
            }
            if(bomb.isExploded() && bomb.isFinished()){
                enemyBombIterator.remove();
            }
        }
        doPhysicsStep(frameTime);
    }


    /**
     * Performs as many physics steps as necessary to catch up to the given frame time.
     * This will update the Box2D world by the given time step.
     * @param frameTime Time since last frame in seconds
     */
    private void doPhysicsStep(float frameTime) {
        this.physicsTime += frameTime;
        while (this.physicsTime >= TIME_STEP) {
            this.world.step(TIME_STEP, VELOCITY_ITERATIONS, POSITION_ITERATIONS);
            this.physicsTime -= TIME_STEP;
        }
    }
    


    /**
     * Create the indestructibleWalls on the map.
     * @param x
     * @param y
     */
    private void createIndestructibleWall(float x, float y){
        IndestructibleWall indestructibleWall = new IndestructibleWall(this.world,this, x, y);
        indestructibleWalls.add(indestructibleWall);
    }

    /**
     * Create the destructibleWalls on the map.
     * @param x
     * @param y
     */
    private void createDestructibleWall(float x, float y){
        DestructibleWall destructibleWall = new DestructibleWall(world, this, x, y);
        destructibleWalls.add(destructibleWall);
    }

    /**
     * Create the entrance on the map.
     * @param x
     * @param y
     */
    private void createEntrance(float x, float y){
        this.entrance = new Entrance(this.world, x, y);
    }

    /**
     * Create the exit on the map.
     * @param x
     * @param y
     */
    public void createExit(float x, float y){
        this.exit = new Exit(this.world, x, y);
    }

    /**
     * Creates an enemy entity at a specified position (x, y) within the game world.
     * @param x The x-coordinate of the enemy's position.
     * @param y The y-coordinate of the enemy's position.
     */
    public void createEnemy(float x, float y){
        Enemy enemy = new Enemy(this.world, this,x, y);
        enemies.add(enemy);
    }

    public void createConcurrentBombPowerUp(float x, float y){
        ConcurrentBombPowerUp concurrentBombPowerUp = new ConcurrentBombPowerUp(this.world, x,y);
        concurrentBombPowerUps.add(concurrentBombPowerUp);
    }

    public void removeConcurrentBombPowerUp(ConcurrentBombPowerUp concurrentBombPowerUp){
        concurrentBombPowerUps.remove(concurrentBombPowerUp);
    }

    public void createBlastRadiusPowerUp(float x, float y){
        BlastRadiusPowerUp blastRadiusPowerUp = new BlastRadiusPowerUp(this.world, x, y);
        blastRadiusPowerUps.add(blastRadiusPowerUp);
    }

    public void removeBlastRadiusPowerUp(BlastRadiusPowerUp blastRadiusPowerUp){
        blastRadiusPowerUps.remove(blastRadiusPowerUp);
    }

    public void createFastPowerUp(float x, float y){
        FastPowerUp fastPowerUp = new FastPowerUp(this.world, x, y);
        fastPowerUps.add(fastPowerUp);
    }

    public void removeFastPowerUp(FastPowerUp fastPowerUp){
        fastPowerUps.remove(fastPowerUp);
    }

    public void createHeartPowerUp(float x, float y){
        HeartPowerUp heartPowerUp = new HeartPowerUp(this.world, x, y);
        heartPowerUps.add(heartPowerUp);
    }

    public void removeHeartPowerUp(HeartPowerUp heartPowerUp){
        heartPowerUps.remove(heartPowerUp);
    }



    /**
     * Loads a game map from a .properties file and initializes all game objects
     * @param filePath  the path to the .properties file containing the map data
     */
    public void loadMap(String filePath){
        blastRadiusPowerUps.clear();
        concurrentBombPowerUps.clear();
        fastPowerUps.clear();
        destructibleWalls.clear();
        indestructibleWalls.clear();
        enemies.clear();
        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))){
            String line;
            while((line = reader.readLine())!=null) {
                if (line.startsWith("#") || line.trim().isEmpty()) continue;

                String[] valueAndType = line.split("=");
                String[] coordinates = valueAndType[0].split(",");
                float x = Math.round(Float.parseFloat(coordinates[0].trim()));
                float y = Math.round(Float.parseFloat(coordinates[1].trim()));
                int type = Integer.parseInt(valueAndType[1].trim());

                switch (type) {
                    case 0:
                        createIndestructibleWall(x, y);
                        break;
                    case 1:
                        createDestructibleWall(x, y);
                        break;
                    case 2:
                        createEntrance(x, y);
                        break;
                    case 3:
                        createEnemy(x, y);
                        break;
                    case 4:
                        createExit(x, y);
                        break;
                    case 5:
                        //createConcurrentBombPowerUp(x, y);
                        DestructibleWall destructibleWall1 = new DestructibleWall(world,this, x, y);
                        destructibleWall1.setHasConcurrentBombPowerUp(true);
                        destructibleWalls.add(destructibleWall1);
                        break;
                    case 6:
                        //createBlastRadiusPowerUp(x, y);
                        DestructibleWall destructibleWall2 = new DestructibleWall(world,this, x, y);
                        destructibleWall2.setHasBlastRadiusPowerUp(true);
                        destructibleWalls.add(destructibleWall2);
                        break;
                }
            }
        }catch(IOException e){
            e.printStackTrace();//show where the error exists
        }

        // Set player position to entrance
        if(entrance != null){
            // Use the entrance position for player initialization
            player.getHitbox().setTransform(entrance.getX(), entrance.getY(),0);
        }
        randomExit();
        randomFastPowerUp();
        randomHeartPowerUp();
    }

    /**
     * generate the random exit on the map.
     * After the map has finished loading, randomly select a location from the list of destructible walls to generate an exit
     * Firstly, look for destructible walls
     * Then, calling the random method in the loadMap method
     * linked with the destroy method in the DestructibleWall class
     */
    private void randomExit(){
        //get a random exit
            Random random = new Random();
            DestructibleWall randomWall = destructibleWalls.get(random.nextInt(destructibleWalls.size()));

            float x = randomWall.getX();
            float y = randomWall.getY();

        //Mark this wall as a hidden exit.
            randomWall.setHasExit(true);
    }

    /**
     * The randomFastPowerUp method is designed to randomly assign a Fast Power-Up to a subset of destructible walls in the game.
     * This is achieved by using a probabilistic approach to determine which walls will contain the power-up.
     * Prevents overlap with three other props
     */
    private void randomFastPowerUp(){
        Random random = new Random();
        destructibleWalls.stream().filter(wall -> !wall.isHasBlastRadiusPowerUp() && !wall.isHasConcurrentBombPowerUp() && !wall.isHasHeartPowerUp())
                .filter(wall -> random.nextDouble() < 0.1)
                .forEach(wall -> {wall.setHasFastPowerUp(true);
                });
    }

    /**
     * Assigns a random heart power-up to destructible walls on the game map.
     * This method iterates through all destructible walls in the game, selecting those that do not already
     * have any type of power-up (blast radius, concurrent bomb, or fast). It applies a 5% probability
     * to randomly assign a heart power-up to eligible walls.
     * The heart power-up is a special collectible that may provide health recovery or other benefits
     * when the player interacts with the wall.
     */
    private void randomHeartPowerUp(){
        Random random = new Random();
        destructibleWalls.stream().filter(wall -> !wall.isHasBlastRadiusPowerUp() && !wall.isHasConcurrentBombPowerUp() && !wall.isHasFastPowerUp())
                .filter(wall -> random.nextDouble() < 0.05)
                .forEach(wall -> {wall.setHasHeartPowerUp(true);});
    }

    /**
     * Retrieves a list of all drawable game objects on the map.
     * This includes the entrance, power-ups, walls, enemies, bombs, and the exit.
     * The method checks the state of each object (e.g., whether a destructible wall is destroyed) and only includes the ones that should be drawn.
     *
     * @return A list of all drawable game objects on the map.
     */
    public List<Drawable> getDrawables() {
        List<Drawable> drawables = new ArrayList<>();
        if (entrance != null) {
            drawables.add(entrance);
        }
        drawables.addAll(blastRadiusPowerUps);
        drawables.addAll(concurrentBombPowerUps);
        drawables.addAll(fastPowerUps);
        drawables.addAll(heartPowerUps);
        drawables.addAll(indestructibleWalls);
        for (int i = 0; i < destructibleWalls.size(); i++) {
            if(!destructibleWalls.get(i).isDestroyed()){
                drawables.add(destructibleWalls.get(i));
            }
        }
        drawables.addAll(enemies);
        for (Bomb bomb : bombs) {
         if(bomb != null){
             drawables.add(bomb);
         }
        }
        for (Bomb enemyBomb : enemyBombs) {
            if(enemyBomb != null){
                drawables.add(enemyBomb);
            }
        }
        if (exit != null){
            drawables.add(exit);
        }
        drawables.addAll(fastPowerUps);
        return drawables;
    }


    /**
     * Places a bomb on the map at the specified coordinates (x, y)
     * if the current number of bombs is below the allowed limit
     * and the spacebar is pressed
     * @param x  the x-coordinate where the bomb will be placed
     * @param y the y-coordinate where the bomb will be placed
     */
  public void placeBomb(float x, float y) {
              Bomb bomb = new Bomb(world, x, y, this);
              bombs.add(bomb);
  }

    /**
     * Allows enemies to place bombs on the map at their current coordinates (x, y)
     * with a small probability on each game update cycle.
     *
     * Bombs placed by enemies are stored in the `enemyBombs` list and can be
     * rendered or processed separately from player bombs.
     *
     * This method ensures that enemy bomb placement happens randomly and is
     * handled independently for each enemy.
     */

    public void enemyRandomPlaceBomb() {
        for (Enemy enemy : enemies) {
            if (Math.random() < 0.0001) {
                float bombX = enemy.getX();
                float bombY = enemy.getY();
                Bomb bomb = new Bomb(world, bombX, bombY,this);
                enemyBombs.add(bomb);
            }
        }
    }


    /**
 * Checks for collisions between the player and enemies on the map.
 * If the player is alive and collides with an enemy, the player will die.
 */
  public void playerCollideEnemy(){
      if(player.isAlive()){
          for (Enemy enemy : enemies) {
              if(Math.abs(player.getX()-enemy.getX()) <= 0.6f && Math.abs(player.getY()- enemy.getY()) <= 0.6f){
                  player.die();
                  break;
              }
          }
      }
  }

    /**
     * checks whether the player has collided with a specified exit point in the game.
     * A collision is determined by comparing the player's position with the exit's position
     * and verifying if they are within a certain proximity.
     * @return If both differences are less than or equal to 0.1, the method returns true, indicating a collision.
     * Otherwise, the method returns false.
     */
  public boolean playerCollideExit(){
      if(Math.abs(player.getX()-exit.getX()) <= 0.3f && Math.abs(player.getY()- exit.getY()) <= 0.3f){
          return true;
      }else {
          return false;
      }
  }

    public List<DestructibleWall> getDestructibleWalls() {
        return destructibleWalls;
    }

    public List<IndestructibleWall> getIndestructibleWalls() {
        return indestructibleWalls;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public World getWorld() {
        return world;
    }

    public BomberQuestGame getGame() {
        return game;
    }

    public List<Bomb> getBombs() {
        return bombs;
    }

    public void setBombs(List<Bomb> bombs) {
        this.bombs = bombs;
    }

    public Exit getExit() {
        return exit;
    }

    public void setExit(Exit exit) {
        this.exit = exit;
    }

    public List<FastPowerUp> getFastPowerUps() {
        return fastPowerUps;
    }

    public List<Bomb> getEnemyBombs() {
        return enemyBombs;
    }

    /** Returns the player on the map. */
    public Player getPlayer() {
        return player;
    }

    /** Returns the flowers on the map. */
    public List<Flowers> getFlowers() {
        return Arrays.stream(flowers).flatMap(Arrays::stream).toList();
    }

    public List<ConcurrentBombPowerUp> getConcurrentBombPowerUps() {
        return concurrentBombPowerUps;
    }

    public List<BlastRadiusPowerUp> getBlastRadiusPowerUps() {
        return blastRadiusPowerUps;
    }

    public List<HeartPowerUp> getHeartPowerUps() {
        return heartPowerUps;
    }

}
