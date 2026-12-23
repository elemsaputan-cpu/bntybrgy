package com.bantay.barangay;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

/** Plays the sound effects and background music in res/raw. */
final class Sound {
    private final SharedPreferences prefs;
    private final SoundPool pool;
    private final int[] ids = new int[Game.SOUND_NAMES.length];
    private final long[] lastPlayed = new long[Game.SOUND_NAMES.length];
    private final Context context;
    private MediaPlayer music;
    private String track = "";
    private boolean active = true;
    float effects, musicLevel;

    Sound(Context context, SharedPreferences prefs) {
        this.context = context;
        this.prefs = prefs;
        effects = prefs.getFloat("effectsVolume", prefs.getBoolean("effects", true) ? .9f : 0);
        musicLevel = prefs.getFloat("musicVolume", prefs.getBoolean("music", true) ? .5f : 0);
        pool = new SoundPool.Builder().setMaxStreams(12)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .build();
        for (int i = 0; i < ids.length; i++) ids[i] = pool.load(context, raw(context, Game.SOUND_NAMES[i]), 1);
        play("music");
    }

    /** Switches the background music. */
    void play(String name) {
        if (name.equals(track)) return;
        track = name;
        if (music != null) music.release();
        music = MediaPlayer.create(context, raw(context, name));
        if (music != null) music.setLooping(true);
        update();
    }

    private static int raw(Context c, String name) {
        return c.getResources().getIdentifier(name, "raw", c.getPackageName());
    }

    void play(int sound) {
        if (effects <= 0 || !active) return;
        long now = System.currentTimeMillis();
        // Many characters act at once; do not stack the same noise.
        boolean voice = sound >= Game.S_MONSTER;
        long gap = voice ? 2200 : sound == Game.S_CHOMP ? 600 : sound == Game.S_HIT ? 250
                : sound == Game.S_DEFENDER + Game.BAWANG ? 900
                : sound >= Game.S_DEFENDER ? 350 : 90;
        if (now - lastPlayed[sound] < gap) return;
        lastPlayed[sound] = now;
        // Monster voices matter most, then defenders, then small noises.
        float volume = effects * (voice ? 1f : sound == Game.S_HIT || sound == Game.S_CHOMP || sound == Game.S_DIE ? .5f : .85f);
        pool.play(ids[sound], volume, volume, voice ? 3 : sound >= Game.S_DEFENDER ? 2 : 1, 0, 1);
    }

    void setVolumes(float newMusic, float newEffects) {
        musicLevel = Math.max(0, Math.min(1, newMusic));
        effects = Math.max(0, Math.min(1, newEffects));
        prefs.edit().putFloat("musicVolume", musicLevel).putFloat("effectsVolume", effects).apply();
        update();
    }

    /** Called when the app goes to the background or comes back. */
    void setActive(boolean on) {
        active = on;
        if (on) pool.autoResume(); else pool.autoPause();
        update();
    }

    private void update() {
        if (music == null) return;
        music.setVolume(musicLevel * .55f, musicLevel * .55f);
        if (musicLevel > 0 && active) {
            if (!music.isPlaying()) music.start();
        } else if (music.isPlaying()) {
            music.pause();
        }
    }
}
