package com.bantay.barangay;

import android.content.SharedPreferences;

/** Lifetime counts and the trophies shown in the Barangay Hall. */
final class Achievements {
    /** name, description, counter, goal */
    static final String[][] LIST = {
            {"First Morning", "Win your first night.", "wins", "1"},
            {"Barangay Hero", "Finish Book 1.", "book1", "1"},
            {"Rain or Shine", "Finish Book 2.", "book2", "1"},
            {"Through the Mist", "Finish Book 3.", "book3", "1"},
            {"Storm Rider", "Finish Book 4.", "book4", "1"},
            {"Eclipse Ender", "Finish Book 5.", "book5", "1"},
            {"Sakura Guardian", "Finish Book 6.", "book6", "1"},
            {"Marble Champion", "Finish Book 7.", "book7", "1"},
            {"Desert Walker", "Finish Book 8.", "book8", "1"},
            {"Frost Breaker", "Finish Book 9.", "book9", "1"},
            {"Living Legend", "Finish Book 10.", "book10", "1"},
            {"Monster Sweeper", "Defeat 100 monsters.", "kills", "100"},
            {"Monster Hunter", "Defeat 1,000 monsters.", "kills", "1000"},
            {"Nightmare of Nightmares", "Defeat 5,000 monsters.", "kills", "5000"},
            {"Rice Farmer", "Collect 5,000 palay.", "palay", "5000"},
            {"Rice Tycoon", "Collect 50,000 palay.", "palay", "50000"},
            {"Boss Slayer", "Defeat 5 bosses.", "bosses", "5"},
            {"Carabao Can Rest", "Win without using a carabao.", "noCarabao", "1"},
            {"Nobody Left Behind", "Win without losing a defender.", "perfect", "1"},
            {"Night Owl", "Survive 5 minutes of Endless Night.", "best", "300"},
    };

    private final SharedPreferences prefs;

    Achievements(SharedPreferences prefs) { this.prefs = prefs; }

    int count(int i) { return Math.min(goal(i), prefs.getInt(LIST[i][2].equals("best") ? "best" : "stat_" + LIST[i][2], 0)); }
    int goal(int i) { return Integer.parseInt(LIST[i][3]); }
    boolean done(int i) { return count(i) >= goal(i); }

    int total() {
        int n = 0;
        for (int i = 0; i < LIST.length; i++) if (done(i)) n++;
        return n;
    }

    /** Adds a finished game to the counts. Returns the name of a newly earned trophy, or null. */
    String record(Game game) {
        boolean[] before = new boolean[LIST.length];
        for (int i = 0; i < LIST.length; i++) before[i] = done(i);
        SharedPreferences.Editor e = prefs.edit();
        add(e, "kills", game.kills);
        add(e, "palay", game.collected);
        add(e, "bosses", game.bossKills);
        if (game.won) {
            add(e, "wins", 1);
            if (game.carabaoUsed == 0) add(e, "noCarabao", 1);
            if (game.lost_defenders == 0) add(e, "perfect", 1);
            if (Game.isBossLevel(game.level)) add(e, "book" + (Game.book(game.level) + 1), 1);
        }
        if (game.level == Game.ENDLESS && (int) game.time > prefs.getInt("best", 0)) e.putInt("best", (int) game.time);
        e.commit();
        for (int i = 0; i < LIST.length; i++) if (!before[i] && done(i)) return LIST[i][0];
        return null;
    }

    private void add(SharedPreferences.Editor e, String key, int amount) {
        e.putInt("stat_" + key, prefs.getInt("stat_" + key, 0) + amount);
    }
}
