package de.tum.cit.ase.bomberquest.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.ase.bomberquest.BomberQuestGame;
import de.tum.cit.ase.bomberquest.audio.MusicTrack;
import de.tum.cit.ase.bomberquest.map.GameMap;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;
import games.spooky.gdx.nativefilechooser.NativeFileChooserCallback;
import games.spooky.gdx.nativefilechooser.NativeFileChooserConfiguration;
import org.w3c.dom.Text;

import static com.badlogic.gdx.scenes.scene2d.ui.Table.Debug.table;
import static de.tum.cit.ase.bomberquest.screen.GameScreen.SCALE;
import static de.tum.cit.ase.bomberquest.screen.GameScreen.TILE_SIZE_PX;


/**
 * The MenuScreen class is responsible for displaying the main menu of the game.
 * It extends the LibGDX Screen class and sets up the UI components for the menu.
 * Menu screen providing map selection and game options.
 * Handles custom map loading and game initialization.
 */
public class MenuScreen implements Screen {

    private final Stage stage;
    private final BomberQuestGame game;
    private OrthographicCamera backgroundCamera;
    private Texture background;


    /**
     * Constructor for MenuScreen. Sets up the camera, viewport, stage, and UI elements.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public MenuScreen(BomberQuestGame game) {
        this.game = game;
        var camera = new OrthographicCamera();
        camera.zoom = 1.5f; // Set camera zoom for a closer view

        Viewport viewport = new ScreenViewport(camera); // Create a viewport with the camera
        stage = new Stage(viewport, game.getSpriteBatch()); // Create a stage for UI elements

        backgroundCamera = new OrthographicCamera();
        backgroundCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        //load the background
        background = new Texture(Gdx.files.internal("texture/parallax-mountain-bg.png"));

        Table table = new Table(); // Create a table for layout
        table.setFillParent(true); // Make the table fill the stage
        stage.addActor(table); // Add the table to the stage

        MusicTrack.BACKGROUND.stop();
        MusicTrack.MENU.reset();
        MusicTrack.MENU.play();

        // Add a label as a title
        table.add(new Label("Bomber Quest", game.getSkin(), "title")).padBottom(80).row();

        // Create and add a button to go to the game screen
        TextButton goToGameButton = new TextButton("Go To Game", game.getSkin());
        table.add(goToGameButton).width(300).row();
        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Dialog dialog = new Dialog("Select Map", game.getSkin()) {
                    @Override
                    protected void result(Object object) {
                        if ("map1".equals(object)) {
                            game.refreshMap();
                            game.setScreen(game.getScreen());
                            game.getMap().loadMap("maps/map-1.properties");
                            game.goToGame();
                        } else if ("map2".equals(object)) {
                            game.refreshMap();
                            game.setScreen(game.getScreen());
                            game.getMap().loadMap("maps/map-2.properties");
                            game.goToGame();
                        } else if ("custom".equals(object)) {
                            createCustomMap();
                        }
                    }
                };
                dialog.text("Please select a map:");
                dialog.button("Map 1","map1");
                dialog.button("Map 2","map2");
                dialog.button("Custom Map","custom");
                dialog.show(stage);
            }

        });

        TextButton continueButton = new TextButton("Continue Game", game.getSkin());
        table.add(continueButton).width(300).row();
        continueButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
               if(game.getCurrentGameScreen() != null){
                    game.getCurrentGameScreen().resume();
                   game.setScreen(game.getCurrentGameScreen());
               }else{
                   game.goToGame();
               }
            }
        });

        TextButton exitButton = new TextButton("Exit Game", game.getSkin());
        table.add(exitButton).width(300).row();
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                Gdx.app.exit();
            }
        });
    }

    /**
     * Creates a custom map selection dialog using the native file chooser.
     * It opens a file selection window that allows the user to browse and select a map file.
     * When a valid map file is selected, it loads the map and transitions to the game screen.
     */
    public void createCustomMap(){
        NativeFileChooser fileChooser = game.getFileChooser();

        NativeFileChooserConfiguration config = new NativeFileChooserConfiguration();
        config.title = "Select a Map File";
        config.directory = Gdx.files.local("maps/"); // 使用 FileHandle 类型

        fileChooser.chooseFile(config, new NativeFileChooserCallback() {
            @Override
            public void onFileChosen(FileHandle file) {
                if (file != null && file.exists()) {
                    game.refreshMap();
                    game.setScreen(game.getScreen());
                    game.getMap().loadMap(file.path());
                    game.goToGame();
                }
            }

            @Override
            public void onCancellation() {
            }

            @Override
            public void onError(Exception exception) {
            }
        });
    }

    /**
     * The render method is called every frame to render the menu screen.
     * The backgroundCamera is used to project the background onto the screen.
     * The background texture is drawn to match the screen's width and height using Gdx.graphics.getWidth() and Gdx.graphics.getHeight().
     * It clears the screen and draws the stage.
     * @param deltaTime The time in seconds since the last render.
     */
    @Override
    public void render(float deltaTime) {
        float frameTime = Math.min(deltaTime, 0.250f); // Cap frame time to 250ms to prevent spiral of death
        ScreenUtils.clear(Color.BLACK);

        game.getSpriteBatch().setProjectionMatrix(backgroundCamera.combined);
        //draw the background
        game.getSpriteBatch().begin();
        //Texture background = new Texture(Gdx.files.internal("texture/parallax-mountain-bg.png"));
        game.getSpriteBatch().draw(background,0,0,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        game.getSpriteBatch().end();

        stage.act(frameTime); // Update the stage
        stage.draw(); // Draw the stage
    }

    /**
     * Resize the stage when the screen is resized.
     * @param width The new width of the screen.
     * @param height The new height of the screen.
     */
    @Override
    public void resize(int width, int height) {
        // update the backgroundCamera
        backgroundCamera.setToOrtho(false, width, height);
        backgroundCamera.update();

        stage.getViewport().update(width, height, true); // Update the stage viewport on resize
    }

    @Override
    public void dispose() {
        // Dispose of the stage when screen is disposed
        stage.dispose();
    }

    @Override
    public void show() {
        //background = new Texture(Gdx.files.internal("texture/parallax-mountain-bg.png"));
        // Set the input processor so the stage can receive input events
        Gdx.input.setInputProcessor(stage);
    }

    // The following methods are part of the Screen interface but are not used in this screen.
    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }
}
