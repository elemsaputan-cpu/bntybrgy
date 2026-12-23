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
        pool = new SoundPool.Builder().setMaxStreams(12)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .build();
        for (int i = 0; i < ids.length; i++) ids[i] = pool.load(context, raw(context, Game.SOUND_NAMES[i]), 1);
        music = MediaPlayer.create(context, raw(context, "music"));
        if (music != null) {
            music.setLooping(true);
            music.setVolume(.22f, .22f);
        }
        update();
    }

    private static int raw(Context c, String name) {
        return c.getResources().getIdentifier(name, "raw", c.getPackageName());
    }

    void play(int sound) {
        if (!effectsOn || !active) return;
        long now = System.currentTimeMillis();
        // Many characters act at once; do not stack the same noise.
        boolean voice = sound >= Game.S_MONSTER;
        long gap = voice ? 2200 : sound == Game.S_CHOMP ? 600 : sound == Game.S_HIT ? 250
                : sound == Game.S_DEFENDER + Game.BAWANG ? 900
                : sound >= Game.S_DEFENDER ? 350 : 90;
        if (now - lastPlayed[sound] < gap) return;
        lastPlayed[sound] = now;
        // Monster voices matter most, then defenders, then small noises.
        float volume = voice ? 1f : sound == Game.S_HIT || sound == Game.S_CHOMP || sound == Game.S_DIE ? .5f : .85f;
        pool.play(ids[sound], volume, volume, voice ? 3 : sound >= Game.S_DEFENDER ? 2 : 1, 0, 1);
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
