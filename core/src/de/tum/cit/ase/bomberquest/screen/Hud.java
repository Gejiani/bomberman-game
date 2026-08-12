package de.tum.cit.ase.bomberquest.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.Body;
import de.tum.cit.ase.bomberquest.map.Bomb;
import de.tum.cit.ase.bomberquest.map.GameMap;
import de.tum.cit.ase.bomberquest.texture.Textures;

/**
 * A Heads-Up Display (HUD) that displays information on the screen.
 * It uses a separate camera so that it is always fixed on the screen.
 * Heads-up display showing game stats, timer and score.
 * Updates and renders UI elements during gameplay.
 */
public class Hud {
    
    /** The SpriteBatch used to draw the HUD. This is the same as the one used in the GameScreen. */
    private final SpriteBatch spriteBatch;
    /** The font used to draw text on the screen. */
    private final BitmapFont font;
    /** The camera used to render the HUD. */
    private final OrthographicCamera camera;
    /** Declare the timer variable */
    private int timer;
    private float elapsedTime = 0f;
    /** Declare the variable for exit unlocked state*/
    private boolean exitOpen;
    private GameScreen gameScreen;
    private int initialEnemies;
    private int point;
    private int lastHeart = 1;
    private int saveTimer;
    
    public Hud(SpriteBatch spriteBatch, BitmapFont font, GameScreen gameScreen) {
        this.spriteBatch = spriteBatch;
        this.font = font;
        this.camera = new OrthographicCamera();
        this.timer = 60;
        this.exitOpen = false;
        this.gameScreen = gameScreen;
        this.initialEnemies = gameScreen.getMap().getEnemies().size();
        this.point = 0;
    }

    /**
     * This method implements a simple countdown timer that decreases the timer value by one every second.
     * @param deltaTime Represents the time interval between frames (in seconds).
     * It is typically passed from the game loop's rendering method to ensure frame rate independence.
     * @return Returns the current remaining time (Type: Integer).
     * If the countdown has ended, the returned value is always 0.
     * If the player kills an enemy, add 10 seconds to the time.
     * if the player kills an enemy, add 100 points.
     */
    public Integer timerCountDown(float deltaTime){
        if(timer > 0) {
            elapsedTime += deltaTime; // uses an internal variable elapsedTime to accumulate the passed deltaTime.
            if (elapsedTime >= 1f) { // Once elapsedTime reaches or exceeds 1 second
                timer--; // The countdown variable timer is decremented by 1.
                elapsedTime = 0f; // The elapsedTime is reset to 0.
            }

            //If the player kills an enemy, add 10 seconds to the time.
            int currentEnemies = gameScreen.getMap().getEnemies().size();
            if (initialEnemies > currentEnemies) {
                timer += 10 * (initialEnemies - currentEnemies);
                point += 100 * (initialEnemies - currentEnemies);
                initialEnemies = currentEnemies;
            }

            //If the timer value becomes less than 0, it is clamped to 0 to prevent negative countdown values.
            if (timer < 0) {
                timer = 0;
            }
        }
        return timer;
    }

    /**
     * Pauses the game by saving the current timer value and setting the timer to 0.
     * This method should be called when the game needs to be temporarily paused, such as when the player presses the Escape key.
     */
    public void pauseGame(){
        saveTimer = timer;
        timer = 0;
    }

    /**
     * Resumes the game by restoring the previously saved timer value.
     * This method should be called when the game needs to be resumed after being paused.
     */
    public void resumeGame(){
        timer = saveTimer;
    }

    /**
     * Updates the player's score based on changes in heart value.
     *
     * The `pointSystem()` method dynamically adjusts the player's score when their heart value
     * increases or decreases. The score is updated as follows:
     *
     * - **When heart value increases:** The score increases by `200` points for each additional heart.
     * - **When heart value decreases:** The score decreases by `200` points for each lost heart.
     *
     * After adjusting the score:
     * - The `lastHeart` variable is updated to reflect the player's current heart value.
     * - The score is clamped to a minimum value of `0` to prevent negative scores.
     *
     * @return The updated score.
     */

    public int pointSystem(){
        int currentHeart = gameScreen.getMap().getPlayer().getHeart();
        if(currentHeart > lastHeart ){
            this.point += 200 * (currentHeart - lastHeart);
            }
        if(currentHeart < lastHeart){
            this.point -= 200 *(lastHeart - currentHeart);
        }
        lastHeart = currentHeart;

        if(point < 0){
            point = 0;
        }
        return point;
    }
    
    /**
     * Renders the HUD on the screen.
     * This uses a different OrthographicCamera so that the HUD is always fixed on the screen.
     */
    public void render() {
        // Render from the camera's perspective
        spriteBatch.setProjectionMatrix(camera.combined);
        // Start drawing
        spriteBatch.begin();
        // Draw the HUD elements
        font.draw(spriteBatch, "Press Esc to Pause!", 10, Gdx.graphics.getHeight() - 10);
        font.draw(spriteBatch, "Timer: " + timer, 10, Gdx.graphics.getHeight() - 40);
        font.draw(spriteBatch, "Bomb Blast Radius: " + Bomb.getBlastRadius() , 10, Gdx.graphics.getHeight() - 70);
        font.draw(spriteBatch, "Concurrent Bombs: " + Bomb.getConcurrentBombs(), 10, Gdx.graphics.getHeight() - 100);
        font.draw(spriteBatch, "Heart: ", 10, Gdx.graphics.getHeight() - 130);
        float heartStartX = 10 + 110;
        int heartSpacing = 25;
        for (int i = 0; i < gameScreen.getMap().getPlayer().getHeart(); i++) {
            spriteBatch.draw(Textures.Heart, heartStartX + (i * heartSpacing), Gdx.graphics.getHeight() - 150);
        }
        font.draw(spriteBatch, "Remaining Enermies: " + gameScreen.getMap().getEnemies().size(), 10, Gdx.graphics.getHeight() - 160);
        if(gameScreen.getMap().getEnemies().isEmpty()){
            font.draw(spriteBatch, "You've defeated all enemies！ Exit Open!" , 10, Gdx.graphics.getHeight() - 220);
        }
        font.draw(spriteBatch, "Points: " + point, 10, Gdx.graphics.getHeight() - 190);
        // Finish drawing
        spriteBatch.end();
    }
    
    /**
     * Resizes the HUD when the screen size changes.
     * This is called when the window is resized.
     * @param width The new width of the screen.
     * @param height The new height of the screen.
     */
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }

    public BitmapFont getFont() {
        return font;
    }

    public GameScreen getGameScreen() {
        return gameScreen;
    }

    public void setGameScreen(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    public int getTimer() {
        return timer;
    }

    public void setTimer(int timer) {
        this.timer = timer;
    }

    public int getPoint() {
        return point;
    }
}
