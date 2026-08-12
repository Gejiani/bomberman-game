package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.World;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import de.tum.cit.ase.bomberquest.texture.Textures;

/**
 * Indestructible wall that blocks movement and bomb blasts.
 */

public class IndestructibleWall extends Wall {

    public IndestructibleWall(World world, GameMap gameMap, float x, float y) {
        super(world,gameMap, x, y, false);
        super.createHitWall(world);
    }

}
