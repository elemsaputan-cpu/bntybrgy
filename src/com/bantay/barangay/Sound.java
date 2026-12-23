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
    private final MediaPlayer music;
    private boolean active = true;
    boolean effectsOn, musicOn;

    Sound(Context context, SharedPreferences prefs) {
        this.prefs = prefs;
        effectsOn = prefs.getBoolean("effects", true);
        musicOn = prefs.getBoolean("music", true);
        pool = new SoundPool.Builder().setMaxStreams(8)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .build();
        for (int i = 0; i < ids.length; i++) ids[i] = pool.load(context, raw(context, Game.SOUND_NAMES[i]), 1);
        music = MediaPlayer.create(context, raw(context, "music"));
        if (music != null) {
            music.setLooping(true);
            music.setVolume(.45f, .45f);
        }
        update();
    }

    private static int raw(Context c, String name) {
        return c.getResources().getIdentifier(name, "raw", c.getPackageName());
    }

    void play(int sound) {
        if (!effectsOn || !active) return;
        long now = System.currentTimeMillis();
        // Many defenders act at once; do not stack the same noise.
        long gap = sound == Game.S_CHOMP ? 450 : sound == Game.S_GROAN ? 2500 : 90;
        if (now - lastPlayed[sound] < gap) return;
        lastPlayed[sound] = now;
        pool.play(ids[sound], 1, 1, 1, 0, 1);
    }

    void toggleEffects() {
        effectsOn = !effectsOn;
        prefs.edit().putBoolean("effects", effectsOn).apply();
    }

    void toggleMusic() {
        musicOn = !musicOn;
        prefs.edit().putBoolean("music", musicOn).apply();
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
        if (musicOn && active) {
            if (!music.isPlaying()) music.start();
        } else if (music.isPlaying()) {
            music.pause();
        }
    }
}
