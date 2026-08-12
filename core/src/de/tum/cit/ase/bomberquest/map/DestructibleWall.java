package de.tum.cit.ase.bomberquest.map;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.utils.Array;
import de.tum.cit.ase.bomberquest.texture.Drawable;
import de.tum.cit.ase.bomberquest.texture.Textures;
/**
 * Destructible wall that can hide power-ups or exit.
 * Can be destroyed by bomb explosions.
 */
public class DestructibleWall extends Wall {
    private GameMap gameMap;
    private boolean hasExit;
    private boolean hasBlastRadiusPowerUp;
    private boolean hasConcurrentBombPowerUp;
    private boolean hasFastPowerUp;
    private boolean hasHeartPowerUp;

    public DestructibleWall(World world, GameMap gameMap, float x, float y) {
        super(world, gameMap,x, y, true);
        super.createHitWall(world);
        this.gameMap = gameMap;
        this.hasExit = false;
        this.hasBlastRadiusPowerUp = false;
        this.hasConcurrentBombPowerUp = false;
        this.hasFastPowerUp = false;
        this.hasHeartPowerUp = false;
    }

    /**
     * The exit should be under the destructible wall, and the exit will only appear when the destructible wall is blown up
     * The BlastRadiusPowerUp should be under the destructible wall
     * The ConcurrentBombPowerUp should be under the destructible wall
     * The FastPowerUp should be under the destructible wall
     */
    public void destroy(){
        if (!isDestroyed()) {
            System.out.println("Destroying wall at " + getX() + ", " + getY());
            System.out.println("Has FastPowerUp?: " + hasFastPowerUp);
            float wallX = getX();
            float wallY = getY();

            // 首先確保移除物理體
            if (body != null) {
                Array<Fixture> fixtures = body.getFixtureList();
                while (fixtures.size > 0) {
                    body.destroyFixture(fixtures.get(0));
                }
                body.getWorld().destroyBody(body);
                body = null;
            }

            // 使用 GameMap 的方法再次確保該位置沒有物理體
            gameMap.removePhysicsBody(wallX, wallY);

            // 設置銷毀標記
            destroyed = true;

            if (hasExit) {
                gameMap.createExit(this.getX(), this.getY());
            }
            if (hasBlastRadiusPowerUp) {
                gameMap.createBlastRadiusPowerUp(this.getX(), this.getY());
            }
            if (hasConcurrentBombPowerUp) {
                gameMap.createConcurrentBombPowerUp(this.getX(), this.getY());
            }

            if(hasFastPowerUp){
                gameMap.createFastPowerUp(this.getX(), this.getY());
            }

            if(hasHeartPowerUp){
                gameMap.createHeartPowerUp(this.getX(),this.getY());
            }

            if (gameMap != null) {
                gameMap.getDestructibleWalls().remove(this);
            }
        }
    }

    public boolean isHasExit() {
        return hasExit;
    }

    public void setHasExit(boolean hasExit) {
        this.hasExit = hasExit;
    }

    public boolean isHasBlastRadiusPowerUp() {
        return hasBlastRadiusPowerUp;
    }

    public void setHasBlastRadiusPowerUp(boolean hasBlastRadiusPowerUp) {
        this.hasBlastRadiusPowerUp = hasBlastRadiusPowerUp;
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    public void setGameMap(GameMap gameMap) {
        this.gameMap = gameMap;
    }

    public boolean isHasConcurrentBombPowerUp() {
        return hasConcurrentBombPowerUp;
    }

    public void setHasConcurrentBombPowerUp(boolean hasConcurrentBombPowerUp) {
        this.hasConcurrentBombPowerUp = hasConcurrentBombPowerUp;
    }

    public boolean isHasFastPowerUp() {
        return hasFastPowerUp;
    }

    public void setHasFastPowerUp(boolean hasFastPowerUp) {
        this.hasFastPowerUp = hasFastPowerUp;
    }

    public boolean isHasHeartPowerUp() {
        return hasHeartPowerUp;
    }

    public void setHasHeartPowerUp(boolean hasHeartPowerUp) {
        this.hasHeartPowerUp = hasHeartPowerUp;
    }
}
