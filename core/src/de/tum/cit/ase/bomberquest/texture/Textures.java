package de.tum.cit.ase.bomberquest.texture;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Contains all texture constants used in the game.
 * It is good practice to keep all textures and animations in constants to avoid loading them multiple times.
 * These can be referenced anywhere they are needed.
 */
public class Textures {

    public static final TextureRegion FLOWERS = SpriteSheet.BASIC_TILES.at(10, 2);

    public static final TextureRegion INDESTRUCTIBLEWALL = SpriteSheet.BASIC_TILES.at(8, 5);

    public static final TextureRegion DESTRUCTIBLEWALL = SpriteSheet.BASIC_TILES.at(6, 8);

    public static final TextureRegion ENTRANCE = SpriteSheet.BASIC_TILES.at(7, 3);

    public static final TextureRegion EXIT = SpriteSheet.BASIC_TILES.at(4, 8);

    public static final TextureRegion CONCURRENTBOMBPOWERUP = SpriteSheet.BOMBERMAN.at(15, 11);

    public static final TextureRegion BLASTRADIUSPOWERUP = SpriteSheet.BOMBERMAN.at(15, 9);

    public static final TextureRegion BOMB = SpriteSheet.BOMBERMAN.at(4, 3);

    public static final TextureRegion EXPLOSIONCENTER = SpriteSheet.BOMBERMAN.at(7, 3);

    public static final TextureRegion EXPLOSIONUP = SpriteSheet.BOMBERMAN.at(6, 3);

    public static final TextureRegion EXPLOSIONDOWN = SpriteSheet.BOMBERMAN.at(8, 3);

    public static final TextureRegion EXPLOSIONRIGHT = SpriteSheet.BOMBERMAN.at(7, 4);

    public static final TextureRegion EXPLOSIONLEFT = SpriteSheet.BOMBERMAN.at(7, 2);

    public static final TextureRegion FastPowerUp = SpriteSheet.BOMBERMAN.at(15,2);

    public static final TextureRegion HeartPowerUp = SpriteSheet.BOMBERMAN.at(15,5);

    public static final TextureRegion Heart = SpriteSheet.OBJECTS.at(1,5);

}
