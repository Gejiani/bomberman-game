package de.tum.cit.ase.bomberquest.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.*;
import de.tum.cit.ase.bomberquest.BomberQuestGame;
import de.tum.cit.ase.bomberquest.audio.MusicTrack;
import de.tum.cit.ase.bomberquest.map.*;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import de.tum.cit.ase.bomberquest.texture.Textures;

import java.awt.*;
import java.util.stream.Collectors;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 * Manages camera, HUD and game state transitions.
 */

public class GameScreen implements Screen {
    
    /**
     * The size of a grid cell in pixels.
     * This allows us to think of coordinates in terms of square grid tiles
     * (e.g. x=1, y=1 is the bottom left corner of the map)
     * rather than absolute pixel coordinates.
     */
    public static final int TILE_SIZE_PX = 16;
    
    /**
     * The scale of the game.
     * This is used to make everything in the game look bigger or smaller.
     */
    public static final int SCALE = 4;

    private final BomberQuestGame game;
    private final SpriteBatch spriteBatch;
    private final GameMap map;
    private final Hud hud;
    private final OrthographicCamera mapCamera;
    private Viewport viewport;
    private Stage stage;
    private float deathTimer = 0f;
    private float winTimer = 0f;


    /**
     * Constructor for GameScreen. Sets up the camera and font.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public GameScreen(BomberQuestGame game) {
        this.game = game;
        this.spriteBatch = game.getSpriteBatch();
        this.map = game.getMap();
        this.hud = new Hud(spriteBatch, game.getSkin().getFont("font"), this);
        // Create and configure the camera for the game view
        this.mapCamera = new OrthographicCamera();
        this.mapCamera.setToOrtho(false);
        this.viewport = new ScreenViewport(mapCamera);
        //this.viewport = new FitViewport(320 * SCALE, 240 * SCALE, mapCamera);
        //this.viewport = new StretchViewport(320 * SCALE, 240 * SCALE, mapCamera);
        MusicTrack.MENU.stop();
        MusicTrack.BACKGROUND.reset();
        MusicTrack.BACKGROUND.play(); // Play some background music
    }



    /**
     * The render method is called every frame to render the game.
     * @param deltaTime The time in seconds since the last render.
     */
    @Override
    public void render(float deltaTime) {

        if(!map.getPlayer().isAlive() || hud.getTimer() == 0) {
            deathTimer += deltaTime;
            if(deathTimer >= 1f) {
                renderGameOver();
            }
            return;
        }

        if(map.getEnemies().isEmpty() && map.getExit() != null && map.playerCollideExit()){
            winTimer += deltaTime;
            if(winTimer >= 1f) {
                renderGameWin();
            }
            return;
        }

        //Check for placing bombs
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if(map.getBombs().size() < Bomb.getConcurrentBombs()){
                map.placeBomb(map.getPlayer().getX(), map.getPlayer().getY());
            }
        }

        // Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pause();
            game.goToMenu();
            return;
        }
        
        // Clear the previous frame from the screen, or else the picture smears
        ScreenUtils.clear(Color.BLACK);

        //Update Countdown
        hud.timerCountDown(deltaTime);

        //Update the Points
        hud.pointSystem();

        // Cap frame time to 250ms to prevent spiral of death
        float frameTime = Math.min(deltaTime, 0.250f);
        
        // Update the map state
        map.tick(frameTime);

        // Update the camera
        updateCamera();
        
        // Render the map on the screen
        renderMap();

        // Render the HUD on the screen
        hud.render();

    }

    /**
     * Renders the "Game Over" screen when the player is no longer alive or the remaining time is 0.
     * Displays a red "Game Over" message and prompts the player to press Enter to return to the main menu.
     * This method is called only when the player is dead.
     */
    public void renderGameOver(){

        if(!map.getPlayer().isAlive() || hud.getTimer() == 0) {
            MusicTrack.LOSE.play();
            hide();
            spriteBatch.begin();
            Label gameOverLabel = new Label("Game Over!", game.getSkin(), "title");
            gameOverLabel.setPosition((Gdx.graphics.getWidth() - gameOverLabel.getWidth()) /2,
                    (Gdx.graphics.getHeight() - gameOverLabel.getHeight()) /2);
            gameOverLabel.setColor(Color.RED);
            gameOverLabel.draw(spriteBatch,1);

            Label pointLabel = new Label("You get " + hud.getPoint() + " POINTS!", game.getSkin());
            pointLabel.setPosition((Gdx.graphics.getWidth() - pointLabel.getWidth()) /2,
                    (Gdx.graphics.getHeight() - pointLabel.getHeight()) /2 - 50);
            pointLabel.setColor(Color.WHITE);
            pointLabel.draw(spriteBatch,1);

            Label returnLabel = new Label("Press Enter to return to Menu", game.getSkin());
            returnLabel.setPosition((Gdx.graphics.getWidth() - returnLabel.getWidth()) /2,
                    (Gdx.graphics.getHeight() - returnLabel.getHeight()) /2 - 100);
            returnLabel.setColor(Color.YELLOW);
            returnLabel.draw(spriteBatch,1);

            spriteBatch.end();

            if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {
                game.goToMenu();
                deathTimer = 0f;
                MusicTrack.LOSE.reset();
            }
        }
    }

    /**
     * Renders the "Game Win" screen when all enemies are dead and the player reach the exit.
     * Displays a red "Game Win" message and prompts the player to press Enter to return to the main menu.
     * This method is called only when the player is dead.
     */
    public void renderGameWin(){
        /*viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);*/
        if(map.getEnemies().isEmpty() && map.playerCollideExit()){
            MusicTrack.WIN.play();
            hide();
            spriteBatch.begin();
            //background
            Texture background = new Texture(Gdx.files.internal("texture/newyear.jpg"));
            spriteBatch.draw(background,0,0,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());


            Label newYear = new Label("Happy Chinese New Year!", game.getSkin(), "title");
            float newYearWidth = newYear.getWidth() * newYear.getFontScaleX();
            float newYearHeight = newYear.getHeight() * newYear.getFontScaleY();
            newYear.setFontScale(0.5f);
            newYear.setAlignment(Align.center);
            newYear.setPosition((Gdx.graphics.getWidth() - newYearWidth) /2,
                    (Gdx.graphics.getHeight() - newYearHeight) /2 + 100);
            newYear.setColor(Color.RED);
            newYear.draw(spriteBatch,1);

            Label gameWinLabel = new Label("Game Win!", game.getSkin(), "title");
            gameWinLabel.setPosition((Gdx.graphics.getWidth() - gameWinLabel.getWidth()) /2,
                    (Gdx.graphics.getHeight() - gameWinLabel.getHeight()) /2);
            gameWinLabel.setColor(Color.RED);
            gameWinLabel.draw(spriteBatch,1);

            Label pointLabel = new Label("You get " + hud.getPoint() + " POINTS!", game.getSkin());
            pointLabel.setPosition((Gdx.graphics.getWidth() - pointLabel.getWidth()) /2,
                    (Gdx.graphics.getHeight() - pointLabel.getHeight()) /2 - 100);
            pointLabel.setColor(Color.BLACK);
            pointLabel.draw(spriteBatch,1);

            Label returnLabel = new Label("Press Enter to return to Menu", game.getSkin());
            returnLabel.setPosition((Gdx.graphics.getWidth() - returnLabel.getWidth()) /2,
                    (Gdx.graphics.getHeight() - returnLabel.getHeight()) /2 - 150);
            returnLabel.setColor(Color.BLACK);
            returnLabel.draw(spriteBatch,1);

            spriteBatch.end();
            if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {
                game.goToMenu();
                winTimer = 0f;
                MusicTrack.WIN.reset();
            }
        }
    }


    /**
     * Updates the camera position to ensure it follows the player while staying within the map boundaries.
     * This method dynamically adjusts the camera to ensure that 80% of the camera view remains within the map,
     * preventing the camera from showing areas outside the playable map.
     */
    private void updateCamera() {
        //Get Player Objects
        Drawable player = map.getPlayer();
        //Get the player's position in the game
        float playerX = player.getX() * TILE_SIZE_PX * SCALE;
        float playerY = player.getY() * TILE_SIZE_PX * SCALE;

        //ensure the Ensure that 80 percent of the area of the camera

        float mapWidth = 20 * TILE_SIZE_PX * SCALE;
        float mapHeight = 20 * TILE_SIZE_PX * SCALE;

        float viewportWidth = viewport.getWorldWidth();
        float viewportHeight = viewport.getWorldHeight();

        //MathUtils.clamp：Limit the position of the camera to stay within the map and avoid the camera going beyond the map boundaries
        //viewportWidth * 0.2f：Make sure that the left edge of the camera always leaves 20% of the viewport width inside the map.
        //mapWidth- viewportWidth * 0.2f：Make sure that the right edge of the camera always leaves 20% of the viewport width inside the map.
        mapCamera.position.x = MathUtils.clamp(playerX, viewportWidth * 0.2f,  mapWidth- viewportWidth * 0.2f);
        mapCamera.position.y = MathUtils.clamp(playerY, viewportHeight * 0.2f, mapHeight - viewportHeight * 0.2f);

        mapCamera.update(); // This is necessary to apply the changes
    }

    /**
     *  Renders the game map and all visible elements, including decorations, players, and bombs. This method is
     *  responsible for correctly rendering the blast waves of exploding bombs while ensuring that the explosion
     *  stops when it encounters unbreakable walls.
     *  Bomb Rendering Logic:
     *  - **Blast Propagation**:
     *  - The blast radius is defined by `Bomb.getBlastRadius()`.
     *  - For each direction, checks if the target position is obstructed by an unbreakable wall.
     *  *    - Stops rendering further blast waves in that direction if obstruction is found.
     *  * - **Explosion Drawing**:
     *  - Calculates the target coordinates (`targetX`, `targetY`) for each segment of the blast wave.
     *  - Scales the textures based on the `tileSize` and `SCALE` constants to match the map's grid size.
     *  - Draws the corresponding explosion texture (`Textures.EXPLOSIONUP`, etc.) at the calculated position.
     */

    private void renderMap() {
        // This configures the spriteBatch to use the camera's perspective when rendering
        viewport.apply();
        spriteBatch.setProjectionMatrix(mapCamera.combined);
        
        // Start drawing
        spriteBatch.begin();
        
        // Render everything in the map here, in order from lowest to highest (later things appear on top)
        // You may want to add a method to GameMap to return all the drawables in the correct order
        for (Flowers flowers : map.getFlowers()) {
            draw(spriteBatch, flowers);
        }


        for (Drawable drawable : map.getDrawables()) {
            draw(spriteBatch, drawable);
        }
        draw(spriteBatch, map.getPlayer());

        for (Bomb bomb : map.getBombs()) {
            int radius = Bomb.getBlastRadius();
            float tileSize = TILE_SIZE_PX * SCALE;
            if (bomb.isExploded()) {
                // up
                for (int i = 1; i <= radius; i++) {
                    boolean blocked = false;
                    float targetX = bomb.getX();
                    float targetY = bomb.getY() + i;

                    // Check for obstruction by unbreakable walls
                    for (IndestructibleWall indestructibleWall : map.getIndestructibleWalls()) {
                        if (Math.abs(indestructibleWall.getX() - targetX) <= 0.5f && Math.abs(indestructibleWall.getY() - targetY) <= 0.5f) {
                            blocked = true;
                            break;
                        }
                    }

                    // Stop upward propagation when encountering an unbreakable wall
                    //Used in the outer loop to stop the blast wave propagation in its entire direction
                    if (blocked) break;

                    // Plotting the blast wave
                    /*targetX * tileSize：targetX is the Box2D coordinates for the X coordinate of the target tile (in tiles).
                    //tileSize is the pixel size of each tile, usually equal to TILE_SIZE_PX * SCALE.
                    Converts the X coordinate of the target tile to pixel coordinates.*/
                    /*Textures.EXPLOSIONUP.getRegionWidth() ：
                    Textures.EXPLOSIONDOWN.getRegionWidth() returns the original width of the texture (usually in pixels).
                    SCALE is a scaling factor used to resize the image for drawing to match the game's visual.*/
                    spriteBatch.draw(Textures.EXPLOSIONUP, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONUP.getRegionWidth() * SCALE, Textures.EXPLOSIONUP.getRegionHeight() * SCALE);
                }

                // down
                for (int i = 1; i <= radius; i++) {
                    boolean blocked = false;
                    float targetX = bomb.getX();
                    float targetY = bomb.getY() - i;

                    for (IndestructibleWall indestructibleWall : map.getIndestructibleWalls()) {
                        if (Math.abs(indestructibleWall.getX() - targetX) <= 0.5f && Math.abs(indestructibleWall.getY() - targetY) <= 0.5f) {
                            blocked = true;
                            break;
                        }
                    }

                    if (blocked) break;

                    spriteBatch.draw(Textures.EXPLOSIONDOWN, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONDOWN.getRegionWidth() * SCALE, Textures.EXPLOSIONDOWN.getRegionHeight() * SCALE);
                }

                // right
                for (int i = 1; i <= radius; i++) {
                    boolean blocked = false;
                    float targetX = bomb.getX() + i;
                    float targetY = bomb.getY();

                    for (IndestructibleWall indestructibleWall : map.getIndestructibleWalls()) {
                        if (Math.abs(indestructibleWall.getX() - targetX) <= 0.5f && Math.abs(indestructibleWall.getY() - targetY) <= 0.5f) {
                            blocked = true;
                            break;
                        }
                    }

                    if (blocked) break;

                    spriteBatch.draw(Textures.EXPLOSIONRIGHT, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONRIGHT.getRegionWidth() * SCALE, Textures.EXPLOSIONRIGHT.getRegionHeight() * SCALE);
                }

                // left
                for (int i = 1; i <= radius; i++) {
                    boolean blocked = false;
                    float targetX = bomb.getX() - i;
                    float targetY = bomb.getY();

                    for (IndestructibleWall indestructibleWall : map.getIndestructibleWalls()) {
                        if (Math.abs(indestructibleWall.getX() - targetX) <= 0.5f && Math.abs(indestructibleWall.getY() - targetY) <= 0.5f) {
                            blocked = true;
                            break;
                        }
                    }

                    if (blocked) break;

                    spriteBatch.draw(Textures.EXPLOSIONLEFT, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONLEFT.getRegionWidth() * SCALE, Textures.EXPLOSIONLEFT.getRegionHeight() * SCALE);
                }
            }
        }

        for (Bomb bomb : map.getEnemyBombs()) {
            float tileSize = TILE_SIZE_PX * SCALE;

            if (bomb.isExploded()) {
                spriteBatch.draw(Textures.EXPLOSIONCENTER, bomb.getX() * tileSize, bomb.getY() * tileSize,
                        Textures.EXPLOSIONCENTER.getRegionWidth() * SCALE, Textures.EXPLOSIONCENTER.getRegionHeight() * SCALE);
                // up
                for (int i = 1; i <= 1; i++) { //set fixed radius to 1
                    boolean blocked = false;
                    float targetX = bomb.getX();
                    float targetY = bomb.getY() + i;

                    for (IndestructibleWall wall : map.getIndestructibleWalls()) {
                        if (Math.abs(wall.getX() - targetX) <= 0.5f && Math.abs(wall.getY() - targetY) <= 0.5f) {
                            blocked = true;
                            break;
                        }
                    }

                    if (blocked) break;

                    spriteBatch.draw(Textures.EXPLOSIONUP, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONUP.getRegionWidth() * SCALE, Textures.EXPLOSIONUP.getRegionHeight() * SCALE);
                }

                // down
                float targetX = bomb.getX();
                float targetY = bomb.getY() - 1;
                boolean blocked = false;

                for (IndestructibleWall wall : map.getIndestructibleWalls()) {
                    if (Math.abs(wall.getX() - targetX) <= 0.5f && Math.abs(wall.getY() - targetY) <= 0.5f) {
                        blocked = true;
                        break;
                    }
                }

                if (!blocked) {
                    spriteBatch.draw(Textures.EXPLOSIONDOWN, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONDOWN.getRegionWidth() * SCALE, Textures.EXPLOSIONDOWN.getRegionHeight() * SCALE);
                }

                // left
                targetX = bomb.getX() - 1;
                targetY = bomb.getY();
                blocked = false;

                for (IndestructibleWall wall : map.getIndestructibleWalls()) {
                    if (Math.abs(wall.getX() - targetX) <= 0.5f && Math.abs(wall.getY() - targetY) <= 0.5f) {
                        blocked = true;
                        break;
                    }
                }

                if (!blocked) {
                    spriteBatch.draw(Textures.EXPLOSIONLEFT, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONLEFT.getRegionWidth() * SCALE, Textures.EXPLOSIONLEFT.getRegionHeight() * SCALE);
                }

                // right
                targetX = bomb.getX() + 1;
                targetY = bomb.getY();
                blocked = false;

                for (IndestructibleWall wall : map.getIndestructibleWalls()) {
                    if (Math.abs(wall.getX() - targetX) <= 0.5f && Math.abs(wall.getY() - targetY) <= 0.5f) {
                        blocked = true;
                        break;
                    }
                }

                if (!blocked) {
                    spriteBatch.draw(Textures.EXPLOSIONRIGHT, targetX * tileSize, targetY * tileSize,
                            Textures.EXPLOSIONRIGHT.getRegionWidth() * SCALE, Textures.EXPLOSIONRIGHT.getRegionHeight() * SCALE);
                }
            }
        }
        // Finish drawing, i.e. send the drawn items to the graphics card
        spriteBatch.end();
    }
    
    /**
     * Draws this object on the screen.
     * The texture will be scaled by the game scale and the tile size.
     * This should only be called between spriteBatch.begin() and spriteBatch.end(), e.g. in the renderMap() method.
     * @param spriteBatch The SpriteBatch to draw with.
     */
    private static void draw(SpriteBatch spriteBatch, Drawable drawable) {
        TextureRegion texture = drawable.getCurrentAppearance();
        // Drawable coordinates are in tiles, so we need to scale them to pixels
        float x = drawable.getX() * TILE_SIZE_PX * SCALE;
        float y = drawable.getY() * TILE_SIZE_PX * SCALE;
        // Additionally scale everything by the game scale
        float width = texture.getRegionWidth() * SCALE;
        float height = texture.getRegionHeight() * SCALE;
        spriteBatch.draw(texture, x, y, width, height);
    }

    /**
     * Called when the window is resized.
     * This is where the camera is updated to match the new window size.
     * @param width The new window width.
     * @param height The new window height.
     */
    @Override
    public void resize(int width, int height) {
        //Update camera viewport size
        //Make sure the camera adapts to the new window size
        viewport.update(width,height,true);
        mapCamera.update();
        hud.resize(width, height);
    }

    // Unused methods from the Screen interface
    @Override
    public void pause() {
        hud.pauseGame();
    }

    @Override
    public void resume() {
        hud.resumeGame();
        MusicTrack.MENU.stop();
        MusicTrack.BACKGROUND.reset();
        MusicTrack.BACKGROUND.play();
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
        ScreenUtils.clear(Color.BLACK);
    }

    @Override
    public void dispose() {

    }

    public GameMap getMap() {
        return map;
    }
}
