package de.tum.cit.ase.bomberquest.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

/**
 * This enum is used to manage the music tracks in the game.
 * Currently, only one track is used, but this could be extended to include multiple tracks.
 * Using an enum for this purpose is a good practice, as it allows for easy management of the music tracks
 * and prevents the same track from being loaded into memory multiple times.
 * See the assets/audio folder for the actual music files.
 * Feel free to add your own music tracks and use them in the game!
 */
public enum MusicTrack {
    
    BACKGROUND("background2.mp3", 0.1f,true),
    CONCUREENTPOWERUP("ConCurrentPowerUp.ogg", 0.5f,false),
    BLASTRADIUSPOWERUP("BlastRadiusPowerUp.ogg",0.5f,false),
    EXPLOSION("Explosion.wav",0.5f, false),
    FASTPOWERUP("spell2.wav", 0.2f, false),
    HEARTPOWERUP("magical_2.ogg", 0.5f,false),
    ENEMYDIE("enemydie.wav",0.5f,false),
    LOSE("lose.ogg",0.6f,false),
    MENU("puzzlemenu.ogg",0.5f,true),
    WIN("win.wav",0.6f,false);

    
    /** The music file owned by this variant. */
    private final Music music;
    private boolean isPlayed = false;
    
    MusicTrack(String fileName, float volume, boolean looping) {
        this.music = Gdx.audio.newMusic(Gdx.files.internal("audio/" + fileName));
        this.music.setLooping(looping);
        this.music.setVolume(volume);
    }
    
    /**
     * Play this music track.
     * This will not stop other music from playing - if you add more tracks, you will have to handle that yourself.
     */
    public void play() {
        if(!isPlayed) {
            this.music.play();
            isPlayed = true;
        }
    }

    public void stop(){
        this.music.stop();
    }
    public void reset(){
        isPlayed = false;
    }

    public static void resetAll(){
        for (MusicTrack musicTrack : MusicTrack.values()) {
            musicTrack.reset();
        }
    }
}
