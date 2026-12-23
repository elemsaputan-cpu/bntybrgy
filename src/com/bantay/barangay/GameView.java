package com.bantay.barangay;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Draws every screen and handles touch. The screen is designed as 1280 x 720 and scaled to fit. */
public class GameView extends View {
    private static final int MENU = 0, PICK = 1, PLAY = 2, GUIDE = 3, STORY = 4, HALL = 5, SETTINGS = 6;
    private static final String CODE = "KAPITAN2026";
    private static final float W = 1280, H = 720, GX = 180, GY = 130, CELL = 115;
    private static final int SHOVEL = -2;
    private static final float CARDS = 756;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final SharedPreferences prefs;
    private final List<Integer> picked = new ArrayList<Integer>();
    private final Sound sound;
    private final Sprites sprites;
    private final Achievements trophies;
    private String[] story = new String[0];
    private int storyLine, storyNext, pickPage, hallPage, settingsReturn, dragging = -1;
    private float storyTime, toastTime;
    private String toast = "", message = "";
    private Game game;
    private int screen = MENU, level = 1, selected = -1, guidePage = 0, book;
    private final Scenery scenery = new Scenery();
    private Bitmap background;
    private int backgroundKey = -1;
    private boolean paused, fast, resultSaved;
    private long last;
    private float scale = 1, offX, offY, clock;

    public GameView(Context context) {
        super(context);
        sprites = new Sprites(context);
        prefs = context.getSharedPreferences("save", Context.MODE_PRIVATE);
        sound = new Sound(context, prefs);
        trophies = new Achievements(prefs);
        book = Game.book(Math.min(Game.LEVELS, unlockedLevel()));
        if (!prefs.getBoolean("intro", false)) tellIntro();
    }

    private String nickname() { return prefs.getString("nickname", "Kapitan"); }

    // ---------- Story ----------
    private void tell(int next, String... lines) {
        story = lines;
        storyLine = 0;
        storyTime = 0;
        storyNext = next;
        screen = STORY;
        sound.play(Game.S_TALK);
    }

    private void tellIntro() {
        tell(MENU,
                "Psst! Over here! I am Mang Kulas, the night watchman. Yes, this is a tabo on my head.",
                "It blocks moonlight, rain and bad ideas. Mostly rain.",
                "Every night the creatures creep closer to our barangay. Aswang! Tiyanak! Very rude, all of them.",
                "Plant palay, place defenders, and do not let anything reach the houses.",
                "If one slips by, a carabao will charge down that lane. But only once!",
                "The people need a new Kapitan of the night watch. That is you!");
    }

    private static final String[] BOOK_STORY = {
            "Ay naku, {name}! First night already. Palay first, then Lola. Lola fears nothing.",
            "The rains are here, {name}. When a tile glows yellow, lightning is coming. Do not stand on it!",
            "Fog, {name}! I once shook hands with a kapre in fog like this. Light a Parol.",
            "Hold your salakot, {name}. The wind tosses monsters from lane to lane.",
            "A blood moon... When it pulses, they run like they owe someone money.",
            "Japan sent visitors, {name}! No palay at the festival. Use what the belt gives you.",
            "Old ruins block the field. Pay 50 palay with Remove and we sweep them away.",
            "Desert monsters! If the ground turns to quicksand, nothing there survives.",
            "Brrr! Frost will freeze our friends. Tap them to warm them up, {name}.",
            "The last book, {name}. Legends from everywhere! Catch the red envelopes for luck."};

    void pause() {
        if (screen == PLAY) paused = true;
        sound.setActive(false);
    }

    void resume() {
        last = 0;
        sound.setActive(true);
    }

    boolean back() {
        if (screen == PLAY && !game.won && !game.lost) paused = !paused;
        else if (screen == STORY) endStory();
        else if (screen == SETTINGS) screen = settingsReturn;
        else if (screen != MENU) screen = MENU;
        else return false;
        invalidate();
        return true;
    }

    private int unlockedLevel() { return prefs.getInt("unlocked", 1); }

    // ---------- Drawing helpers ----------
    private void box(Canvas c, float x, float y, float w, float h, float round, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        r.set(x, y, x + w, y + h);
        c.drawRoundRect(r, round, round, p);
    }

    private void text(Canvas c, String s, float x, float y, float size, int color, boolean center) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setTextSize(size);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextAlign(center ? Paint.Align.CENTER : Paint.Align.LEFT);
        if ((color & 0xffffff) > 0xa00000 && size >= 18) {
            p.setColor(0x90000000);
            c.drawText(s, x + size * .06f, y + size * .08f, p);
            p.setColor(color);
        }
        c.drawText(s, x, y, p);
    }

    private void button(Canvas c, String s, float x, float y, float w, float h, int color) {
        box(c, x, y + 5, w, h, 18, 0x60000000);
        box(c, x, y, w, h, 18, Art.mix(color, 0xff000000, .3f));
        box(c, x + 3, y + 3, w - 6, h - 9, 15, color);
        box(c, x + 10, y + 7, w - 20, h * .28f, 10, 0x30ffffff);
        text(c, s, x + w / 2, y + h / 2 + 11, 30, 0xffffffff, true);
    }

    private static boolean in(float px, float py, float x, float y, float w, float h) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    private void grain(Canvas c, float x, float y, float s) {
        box(c, x - s, y - s * 1.3f, s * 2, s * 2.6f, s, 0xffffd54f);
        box(c, x - s * .25f, y - s, s * .5f, s * 2, s * .25f, 0xfffff8e1);
    }

    /** Scenery is painted once into a picture at the screen's own sharpness, then reused. */
    private void backdrop(Canvas c, int look, boolean field) {
        int key = look * 2 + (field ? 1 : 0);
        int w = Math.max(1, (int) (W * scale)), h = Math.max(1, (int) (H * scale));
        if (background == null || backgroundKey != key || background.getWidth() != w) {
            background = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas b = new Canvas(background);
            b.scale(scale, scale);
            if (field) scenery.field(b, look, GX, GY, CELL);
            else scenery.sky(b, look);
            backgroundKey = key;
        }
        r.set(0, 0, W, H);
        p.setShader(null);
        p.setColor(0xffffffff);
        c.drawBitmap(background, null, r, p);
    }

    // ---------- Frame ----------
    @Override
    protected void onDraw(Canvas canvas) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(.05f, (now - last) / 1e9f);
        last = now;
        clock += dt;

        if (screen == PLAY && !paused) {
            game.update(dt);
            if (fast) game.update(dt);
            if ((game.won || game.lost) && !resultSaved) saveResult();
        }

        if (game != null) {
            for (int s : game.sounds) sound.play(s);
            game.sounds.clear();
        }

        sound.play(screen == PLAY && Game.isBossLevel(level) ? "music_boss"
                : (screen == PLAY || screen == PICK) && Game.book(level) >= 5 ? "music_world" : "music");

        scale = Math.min(getWidth() / W, getHeight() / H);
        offX = (getWidth() - W * scale) / 2;
        offY = (getHeight() - H * scale) / 2;
        canvas.drawColor(0xff000000);
        canvas.save();
        canvas.translate(offX, offY);
        canvas.scale(scale, scale);
        canvas.clipRect(0, 0, W, H);
        if (screen == MENU) drawMenu(canvas);
        else if (screen == PICK) drawPick(canvas);
        else if (screen == GUIDE) drawGuide(canvas);
        else if (screen == STORY) drawStory(canvas, dt);
        else if (screen == HALL) drawHall(canvas);
        else if (screen == SETTINGS) drawSettings(canvas);
        else drawPlay(canvas);
        if (toastTime > 0) {
            toastTime -= dt;
            box(canvas, 340, 640, 600, 64, 20, 0xf0ffb300);
            star(canvas, 385, 672, 24, 0xffffffff);
            text(canvas, toast, 660, 682, 28, 0xff3e2723, true);
        }
        canvas.restore();
        postInvalidateOnAnimation();
    }

    private void saveResult() {
        resultSaved = true;
        if (game.won) {
            SharedPreferences.Editor e = prefs.edit();
            e.putInt("unlocked", Math.max(unlockedLevel(), Math.min(Game.LEVELS, level + 1)));
            e.commit();
        }
        String earned = trophies.record(game);
        if (earned != null) {
            toast = "Achievement: " + earned;
            toastTime = 5;
            game.sounds.add(Game.S_ACHIEVE);
        }
    }

    private void drawMenu(Canvas c) {
        backdrop(c, book, false);
        text(c, "BANTAY BARANGAY", 640, 84, 70, 0xffffd54f, true);
        sprites.kulas(c, 110, 110, 150, clock, false);
        sprites.monster(c, book == 0 ? Game.ASWANG : Game.newestMonster(book * Game.PER_BOOK + 11), 1085, 105, 110, clock, false);
        text(c, "Tap Mang Kulas for a tip", 110, 185, 16, 0xffe8eaf6, true);
        int open = unlockedLevel();
        button(c, "<", 250, 115, 80, 64, book > 0 ? 0xff5c6bc0 : 0xff37474f);
        button(c, ">", 950, 115, 80, 64, book < Game.BOOKS - 1 ? 0xff5c6bc0 : 0xff37474f);
        boolean openBook = open > book * Game.PER_BOOK;
        box(c, 345, 115, 590, 64, 16, openBook ? 0xffffb300 : 0xdd37474f);
        text(c, "Book " + (book + 1) + ": " + Game.BOOK_NAME[book] + (openBook ? "" : " (locked)"), 640, 158, 30,
                openBook ? 0xff3e2723 : 0xff90a4ae, true);
        text(c, Game.BOOK_TWIST[book], 640, 218, 24, 0xffe8eaf6, true);
        for (int i = 0; i < Game.PER_BOOK; i++) {
            int n = book * Game.PER_BOOK + i + 1;
            float x = 100 + (i % 4) * 275, y = 240 + (i / 4) * 115;
            boolean ok = n <= open, boss = Game.isBossLevel(n);
            int color = !ok ? 0xcc37474f : boss ? 0xffad1457 : Game.isConveyor(n) ? 0xff00695c
                    : Game.isTreasure(n) ? 0xff8d6e00 : 0xff2e7d32;
            box(c, x, y + 7, 255, 100, 18, 0x90000000);
            box(c, x, y, 255, 100, 18, color);
            box(c, x + 10, y + 7, 235, 26, 10, 0x22ffffff);
            text(c, "Level " + (i + 1), x + 127, y + 43, 32, ok ? 0xffffffff : 0xff90a4ae, true);
            text(c, ok ? Game.LEVEL_NAME[n] : "Locked", x + 127, y + 78, 22, ok ? 0xfff1f8e9 : 0xff90a4ae, true);
        }
        button(c, "Guide", 40, 600, 190, 80, 0xff6a1b9a);
        button(c, "Barangay Hall", 245, 600, 250, 80, 0xff8d6e00);
        boolean endless = open >= 6;
        int best = prefs.getInt("best", 0);
        button(c, !endless ? "Endless: reach Level 6" : "Endless Night" + (best > 0 ? "  (best " + best / 60 + "m " + best % 60 + "s)" : ""),
                510, 600, 500, 80, endless ? 0xffc62828 : 0xff37474f);
        button(c, "Settings", 1025, 600, 215, 80, 0xff00838f);
        text(c, "Welcome, " + nickname() + "!", 640, 710, 22, 0xfffff59d, true);
    }

    // ---------- Story, Barangay Hall and Settings ----------
    private void drawStory(Canvas c, float dt) {
        backdrop(c, book, false);
        float before = storyTime;
        storyTime += dt;
        String line = story[storyLine].replace("{name}", nickname());
        int shown = Math.min(line.length(), (int) (storyTime * 45));
        boolean talking = shown < line.length();
        if (talking && (int) (before * 2.2f) != (int) (storyTime * 2.2f)) sound.play(Game.S_TALK);
        sprites.kulas(c, 250, 480, 420, clock, talking);
        box(c, 450, 170, 780, 330, 36, 0x80000000);
        box(c, 450, 160, 780, 330, 36, 0xfffff8e1);
        text(c, "Mang Kulas", 490, 215, 32, 0xff8d4a00, false);
        paragraph(c, line.substring(0, shown), 490, 270, 700, 32, 0xff3e2723);
        if (!talking) text(c, "Tap to continue", 1080, 470, 22, 0xff8d6e63, true);
        button(c, "Skip", 1040, 600, 200, 80, 0xff546e7a);
    }

    private void paragraph(Canvas c, String s, float x, float y, float width, float size, int color) {
        p.setTextSize(size);
        String row = "";
        for (String word : s.split(" ")) {
            String next = row.length() == 0 ? word : row + " " + word;
            p.setTextSize(size);
            if (p.measureText(next) > width && row.length() > 0) {
                text(c, row, x, y, size, color, false);
                y += size * 1.35f;
                row = word;
            } else {
                row = next;
            }
        }
        text(c, row, x, y, size, color, false);
    }

    private void endStory() {
        screen = storyNext;
        if (!prefs.getBoolean("intro", false)) {
            SharedPreferences.Editor e = prefs.edit();
            e.putBoolean("intro", true);
            e.commit();
            askNickname();
        }
    }

    private void askNickname() {
        Dialogs.ask(getContext(), "What is your nickname?", nickname(), 14, new Dialogs.Answer() {
            @Override
            public void got(String name) {
                if (name.length() == 0) return;
                SharedPreferences.Editor e = prefs.edit();
                e.putString("nickname", name);
                e.commit();
                invalidate();
            }
        });
    }

    private void askCode() {
        Dialogs.ask(getContext(), "Developer code", "", 20, new Dialogs.Answer() {
            @Override
            public void got(String code) {
                SharedPreferences.Editor e = prefs.edit();
                if (code.equalsIgnoreCase(CODE)) {
                    if (!prefs.getBoolean("cheated", false)) e.putInt("realUnlocked", unlockedLevel());
                    e.putBoolean("cheated", true);
                    e.putInt("unlocked", Game.LEVELS);
                    message = "All levels unlocked!";
                } else if (code.equalsIgnoreCase("RESTORE") && prefs.getBoolean("cheated", false)) {
                    e.putInt("unlocked", prefs.getInt("realUnlocked", 1));
                    e.putBoolean("cheated", false);
                    message = "Your own progress is back.";
                } else {
                    message = "That code does nothing.";
                }
                e.commit();
                invalidate();
            }
        });
    }

    private static final int HALL_ROWS = 10;

    private void drawHall(Canvas c) {
        backdrop(c, 0, false);
        // The barangay hall itself.
        box(c, 40, 150, 340, 420, 10, 0xfff5e6c8);
        p.setColor(0xffb23b2e);
        starPath.reset();
        starPath.moveTo(20, 165);
        starPath.lineTo(210, 60);
        starPath.lineTo(400, 165);
        starPath.close();
        p.setStyle(Paint.Style.FILL);
        c.drawPath(starPath, p);
        for (int i = 0; i < 3; i++) box(c, 60 + i * 108, 200, 30, 370, 8, 0xffffffff);
        box(c, 150, 420, 120, 150, 40, 0xff6d4c41);
        box(c, 90, 215, 240, 54, 10, 0xff1b5e20);
        text(c, "BARANGAY HALL", 210, 252, 26, 0xffffffff, true);
        sprites.kulas(c, 210, 520, 170, clock, false);
        text(c, nickname() + "'s trophies: " + trophies.total() + " / " + Achievements.LIST.length, 420, 62, 36, 0xffffd54f, false);
        for (int i = hallPage * HALL_ROWS; i < Math.min(Achievements.LIST.length, (hallPage + 1) * HALL_ROWS); i++) {
            float y = 82 + (i - hallPage * HALL_ROWS) * 53;
            boolean done = trophies.done(i);
            box(c, 420, y, 830, 49, 12, done ? 0xf0f9a825 : 0xd0263238);
            star(c, 450, y + 25, 19, done ? 0xffffffff : 0xff607d8b);
            text(c, Achievements.LIST[i][0], 485, y + 33, 22, done ? 0xff3e2723 : 0xffffffff, false);
            text(c, Achievements.LIST[i][1], 745, y + 32, 18, done ? 0xff3e2723 : 0xffb0bec5, false);
            text(c, trophies.count(i) + "/" + trophies.goal(i), 1190, y + 32, 18, done ? 0xff3e2723 : 0xffb0bec5, true);
        }
        button(c, "Back", 40, 622, 220, 75, 0xff546e7a);
        button(c, "More trophies", 920, 622, 320, 75, 0xff6a1b9a);
    }

    private void slider(Canvas c, String label, float y, float value) {
        text(c, label, 270, y + 10, 32, 0xffffffff, false);
        box(c, 500, y - 8, 420, 16, 8, 0xff263238);
        box(c, 500, y - 8, 420 * value, 16, 8, 0xff26c6da);
        box(c, 500 + 420 * value - 24, y - 24, 48, 48, 24, 0xffffffff);
        text(c, Math.round(value * 100) + "%", 980, y + 10, 30, 0xffffffff, true);
    }

    private void drawSettings(Canvas c) {
        backdrop(c, book, false);
        box(c, 220, 60, 840, 530, 30, 0xe0141b2d);
        text(c, "Settings", 640, 125, 48, 0xffffd54f, true);
        slider(c, "Music", 200, sound.musicLevel);
        slider(c, "Sounds", 290, sound.effects);
        button(c, "Nickname: " + nickname(), 300, 360, 680, 75, 0xff5c6bc0);
        button(c, "Watch the intro", 300, 455, 330, 75, 0xff2e7d32);
        button(c, "Developer code", 650, 455, 330, 75, 0xff6a1b9a);
        text(c, message, 640, 565, 24, 0xfffff59d, true);
        button(c, "Back", 40, 622, 220, 75, 0xff546e7a);
    }

    private void openSettings(int from) {
        settingsReturn = from;
        message = "";
        screen = SETTINGS;
    }

    /** Books 2 to 5 let you bring one more defender. */
    private int slots() { return level > Game.PER_BOOK || level == Game.ENDLESS ? 8 : 7; }

    private boolean allowed(int type) { return !Game.isTreasure(level) || !Game.isProducer(type); }

    /** You must fill every slot, or bring everyone if you have fewer defenders than slots. */
    private int required() {
        int n = 0;
        for (int i = 0; i < Game.unlockedCount(level); i++) if (allowed(i)) n++;
        return Math.min(slots(), n);
    }

    private boolean ready() { return Game.isConveyor(level) || picked.size() == required(); }

    private float cardStep() { return CARDS / slots(); }

    private void openPick(int chosen) {
        level = chosen;
        if (chosen > 0) book = Game.book(chosen);
        picked.clear();
        int n = Game.unlockedCount(level);
        // Suggest a team: palay, the newest defenders, then reliable basics.
        if (!Game.isTreasure(level)) picked.add(Game.PALAY);
        if (level > 0) {
            for (int i = n - 1; i > 0 && picked.size() < 4; i--) picked.add(i);
        }
        int[] basics = {Game.ASIN, Game.BAWANG, Game.LOLA, Game.SILI, Game.KALAMANSI, Game.PAROL,
                Game.TIRADOR, Game.SINIGANG};
        for (int i : basics)
            if (i < n && picked.size() < required() && !picked.contains(i)) picked.add(i);
        for (int i = 0; i < n && picked.size() < required(); i++)
            if (allowed(i) && !picked.contains(i)) picked.add(i);
        if (Game.isConveyor(level)) picked.clear();
        pickPage = 0;
        screen = PICK;
        // Mang Kulas introduces each book the first time you enter it.
        int bit = chosen > 0 ? 1 << Game.book(chosen) : 0;
        if (chosen > 0 && Game.page(chosen) == 1 && (prefs.getInt("toldBooks", 0) & bit) == 0) {
            SharedPreferences.Editor e = prefs.edit();
            e.putInt("toldBooks", prefs.getInt("toldBooks", 0) | bit);
            e.commit();
            tell(PICK, BOOK_STORY[Game.book(chosen)]);
        }
    }

    private static final int PICK_PAGE = 36;
    private static float pickX(int i) { return 33 + (i % PICK_PAGE % 9) * 136; }
    private static float pickY(int i) { return 116 + (i % PICK_PAGE / 9) * 115; }

    private void drawPick(Canvas c) {
        backdrop(c, Game.book(level), false);
        text(c, (level == 0 ? "" : "Book " + (Game.book(level) + 1) + ", Level " + Game.page(level) + ": ") + Game.LEVEL_NAME[level], 40, 55, 38, 0xffffd54f, false);
        int n = Game.unlockedCount(level);
        if (Game.isConveyor(level)) {
            text(c, "CONVEYOR NIGHT", 640, 250, 52, 0xff80cbc4, true);
            text(c, "Cards arrive on their own and cost nothing. Just place them!", 640, 310, 30, 0xffffffff, true);
            for (int i = 0; i < 6; i++) {
                box(c, 215 + i * 145, 350, 130, 130, 16, 0xff37474f);
                sprites.defender(c, n - 1 - i, 280 + i * 145, 418, 90, clock, 0);
            }
        } else {
            text(c, "Choose " + required() + " defenders (" + picked.size() + " of " + required() + ")"
                    + (Game.isTreasure(level) ? ". Treasure Night: nothing grows!" : ""), 40, 97, 25,
                    ready() ? 0xffa5d6a7 : 0xffffab91, false);
            for (int i = pickPage * PICK_PAGE; i < Math.min(n, (pickPage + 1) * PICK_PAGE); i++) {
                float x = pickX(i), y = pickY(i);
                boolean on = picked.contains(i);
                box(c, x, y + 4, 128, 109, 14, 0x80000000);
                box(c, x, y, 128, 109, 14, on ? 0xff43a047 : allowed(i) ? 0xee37474f : 0x80212121);
                sprites.defender(c, i, x + 64, y + 45, 70, 1, 0);
                text(c, Game.D_NAME[i], x + 64, y + 89, 18, allowed(i) ? 0xffffffff : 0xff78909c, true);
                text(c, Game.D_COST[i] + " palay", x + 64, y + 105, 15, 0xffffe082, true);
            }
            if (n > PICK_PAGE) button(c, pickPage == 0 ? "More >" : "< Back", 1060, 35, 180, 62, 0xff5c6bc0);
        }

        box(c, 215, 580, 830, 134, 18, 0xe0141b2d);
        text(c, "Coming:", 232, 611, 21, 0xffef9a9a, false);
        List<Integer> foes = Game.monstersFor(level);
        float step = Math.min(62, 690f / Math.max(1, foes.size()));
        for (int i = 0; i < foes.size(); i++)
            sprites.monster(c, foes.get(i), 350 + i * step, 606, Math.min(48, step), clock, false);
        int def = Game.newDefender(level), foe = Game.newMonster(level);
        float y = 658;
        if (def >= 0) {
            sprites.defender(c, def, 252, y - 4, 46, clock, 0);
            text(c, "NEW  " + Game.D_NAME[def] + ": " + Game.D_DESC[def], 285, y + 4, 19, 0xffa5d6a7, false);
            y += 40;
        }
        if (foe >= 0) {
            sprites.monster(c, foe, 252, y - 4, 42, clock, false);
            text(c, "NEW  " + Game.M_NAME[foe] + ": " + Game.M_DESC[foe], 285, y + 4, 19, 0xffffab91, false);
        }
        if (Game.isBossLevel(level))
            text(c, "BOSS:  " + Game.BOSS_NAME[Game.book(level)], 285, y + 4, 23, 0xffffab91, false);
        button(c, "Back", 25, 615, 170, 80, 0xff546e7a);
        button(c, ready() ? "Start!" : "Pick " + (required() - picked.size()), 1065, 615, 190, 80,
                ready() ? 0xffef6c00 : 0xff37474f);
    }

    private void start() {
        game = new Game(level, System.nanoTime());
        selected = -1;
        paused = false;
        resultSaved = false;
        screen = PLAY;
    }

    private void drawPlay(Canvas c) {
        int look = Game.book(level);
        backdrop(c, look, true);
        for (int row = 0; row < Game.ROWS; row++) {
            float pos = game.carabao[row];
            if (pos != -2) Art.carabao(c, pos < 0 ? GX - 45 : GX + pos * CELL, GY + row * CELL + 65, clock + row, pos >= 0);
        }
        drawGround(c);
        for (Game.Defender d : game.defenders) {
            float x = GX + (d.col + .5f) * CELL, y = GY + (d.row + .5f) * CELL;
            if (game.sand[d.row][d.col] > 0) y += 8;
            sprites.defender(c, d.type, x, y, 100 * depth(d.row), clock + d.col, d.anim);
            if (game.frost[d.row][d.col] > 0) {
                box(c, x - 46, y - 50, 92, 100, 18, 0x9081d4fa);
                box(c, x - 34, y - 40, 14, 40, 7, 0x90ffffff);
                text(c, "TAP!", x, y + 8, 24, 0xffffffff, true);
            }
            float full = Game.D_HP[d.type];
            if (full < 9000 && d.hp < full) health(c, x, y + 50, d.hp / full, 0xff66bb6a);
        }
        for (int row = 0; row < Game.ROWS; row++) {
            for (Game.Monster m : game.monsters) {
                if (m.row != row) continue;
                float x = GX + m.x * CELL, y = GY + (row + .5f) * CELL - 5;
                if (m.flies()) y -= 22 + (float) Math.sin(m.age * 3) * 6;
                float size = m.type == Game.BAKUNAWA ? 210 : m.boss ? 180
                        : m.type == Game.BUNGISNGIS || m.type == Game.KAPRE ? 126 : 106;
                size *= depth(row) * (m.variant == 3 ? 1.28f : 1);
                if (m.variant == 4 && m.hp < m.maxHp * .5f) {
                    p.setColor(0x60ff1744);
                    c.drawCircle(x, y, 52 + (float) Math.sin(clock * 12) * 5, p);
                }
                if (m.boss) {
                    p.setColor(0x50ff1744);
                    c.drawCircle(x, y, 85 + (float) Math.sin(clock * 5) * 8, p);
                }
                // A monster that was just hit flinches.
                float flinch = m.hit / .15f;
                if (m.hidden) {
                    box(c, x - 34, y + 18, 68, 30, 15, 0xff5d4037);
                    for (int i = 0; i < 3; i++)
                        box(c, x - 30 + i * 24, y + 8 + (float) Math.sin(clock * 9 + i * 2) * 7, 13, 13, 6, 0xff8d6e63);
                    continue;
                }
                sprites.monster(c, m.type, x + flinch * 5, y, size * (1 + flinch * .07f),
                        m.stun > 0 ? 0 : m.age * (m.eating ? 2 : 1), m.faded);
                if (m.variant > 0) drawVariant(c, m, x, y, size);
                if (m.boss) Art.crown(c, x - (m.type == Game.BAKUNAWA ? 55 : 5), y - size * (m.type == Game.BAKUNAWA ? .47f : .62f), 65);
                if (m.slow > 0) {
                    box(c, x - 25, y + 40, 50, 8, 4, 0x9964b5f6);
                    for (int i = 0; i < 3; i++)
                        box(c, x - 26 + i * 24, y - 20 + (clock * 40 + i * 17) % 45, 7, 10, 4, 0xccc6ff00);
                }
                if (m.stun > 0)
                    for (int i = 0; i < 3; i++) {
                        double a = clock * 5 + i * 2.1;
                        star(c, x + (float) Math.cos(a) * 30, y - 50 + (float) Math.sin(a) * 9, 10, 0xfffff176);
                    }
                if (m.hit > .08f) star(c, x - 22, y - 4, 20 * flinch, 0xffffffff);
                if (m.hp < m.maxHp && !m.boss)
                    health(c, x, y + 52, m.hp / m.maxHp, 0xffef5350);
            }
        }
        for (Game.Shot s : game.shots) {
            float x = GX + s.x * CELL, y = GY + (s.row + .4f) * CELL;
            if (s.kind == 3) {
                float k = (s.x - s.startX) / Math.max(.1f, s.targetX - s.startX);
                y -= (float) Math.sin(Math.PI * Math.min(1, k)) * 90;
            }
            if (s.kind == 10) {
                sprites.defender(c, 27, x, y + 8, 80, clock * 4, 0);
                continue;
            }
            int[] colors = {0xffffffff, 0xffc6ff00, 0xffb0bec5, 0xffff9800, 0xffe0b77d, 0xfffff176, 0xffcfd8dc,
                    0xff455a64, 0xffef9a9a, 0xffff6d00, 0xff795548, 0xffcfd8dc, 0xff76ff03};
            int color = colors[s.kind];
            if (s.kind == 11) {
                star(c, x, y, 18, 0xff263238);
                star(c, x, y, 13, 0xffeceff1);
                continue;
            }
            float size = s.kind == 3 || s.kind == 7 ? 18 : s.kind == 2 ? 13 : 10;
            if (s.kind == 6) {
                box(c, x - 46, y - 4, 56, 8, 4, 0xff8d6e63);
                star(c, x + 12, y, 15, 0xffeceff1);
                continue;
            }
            for (int i = 3; i >= 1; i--) {
                p.setColor(((90 - i * 20) << 24) | (color & 0xffffff));
                c.drawCircle(x - i * 14, y, size * (1 - i * .2f), p);
            }
            if (s.kind == 0) {
                star(c, x, y, 17, 0xffb3e5fc);
                star(c, x, y, 11, 0xffffffff);
            } else {
                box(c, x - size - 3, y - size - 3, size * 2 + 6, size * 2 + 6, size + 3, 0xff2b1b2e);
                box(c, x - size, y - size, size * 2, size * 2, size, color);
                box(c, x - size * .55f, y - size * .6f, size * .6f, size * .6f, size * .3f, 0xccffffff);
            }
        }
        if (look == 2) {
            for (int row = 0; row < Game.ROWS; row++) {
                boolean cleared = false;
                for (Game.Defender d : game.defenders) if (d.row == row && d.type == Game.PAROL) cleared = true;
                if (!cleared) scenery.fog(c, GX + 6.6f * CELL, GY + row * CELL, CELL, clock);
            }
        }
        drawEffects(c);
        for (Game.Drop d : game.drops) {
            float x = GX + d.x * CELL, y = GY + d.y * CELL;
            float pulse = 1 + (float) Math.sin(clock * 6 + d.x) * .12f;
            box(c, x - 34 * pulse, y - 34 * pulse, 68 * pulse, 68 * pulse, 34 * pulse, 0x45fff59d);
            box(c, x - 24, y - 24, 48, 48, 24, 0x70ffee58);
            grain(c, x - 9, y + 3, 9);
            grain(c, x + 9, y - 3, 9);
            star(c, x + 18, y - 18, 9 * pulse, 0xffffffff);
        }
        if (game.envelope != null) {
            float x = GX + game.envelope.x * CELL, y = GY + game.envelope.y * CELL;
            box(c, x - 30, y - 38, 60, 76, 10, 0xffffca28);
            box(c, x - 26, y - 34, 52, 68, 8, 0xffd32f2f);
            box(c, x - 13, y - 12, 26, 26, 13, 0xffffca28);
        }
        if (game.frenzy > 0) box(c, 0, 122, W, H - 122, 0, 0x30ff1744);
        scenery.weather(c, look, clock);
        drawHud(c);
        for (Game.Monster m : game.monsters) {
            if (!m.boss) continue;
            box(c, 390, 130, 500, 30, 12, 0xd0000000);
            box(c, 394, 134, 492 * Math.max(0, m.hp / m.maxHp), 22, 9, 0xffe53935);
            text(c, Game.BOSS_NAME[look], 640, 153, 20, 0xffffffff, true);
        }
        if (game.bannerTime > 0 && !game.won && !game.lost) {
            box(c, 290, 335, 700, 75, 20, 0xc0000000);
            text(c, game.banner, 640, 383, 32, 0xffffffff, true);
        }
        if (paused || game.won || game.lost) drawOverlay(c);
    }

    private final Path starPath = new Path();

    private void star(Canvas c, float x, float y, float radius, int color) {
        starPath.reset();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            float d = i % 2 == 0 ? radius : radius * .32f;
            float px = x + (float) Math.cos(a) * d, py = y + (float) Math.sin(a) * d;
            if (i == 0) starPath.moveTo(px, py);
            else starPath.lineTo(px, py);
        }
        starPath.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(starPath, p);
    }

    /** Pieces flying outwards from a point, falling a little as they go. */
    private void burst(Canvas c, float x, float y, int count, float age, float speed, float size, int alpha, int rgb) {
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < count; i++) {
            double a = i * 2 * Math.PI / count + (i % 2) * .4;
            float d = age * speed * (i % 2 == 0 ? 1 : .65f);
            p.setColor((alpha << 24) | rgb);
            c.drawCircle(x + (float) Math.cos(a) * d, y + (float) Math.sin(a) * d + age * age * 220,
                    size * (1 - age), p);
        }
    }

    private static float depth(int row) { return .92f + row * .04f; }

    /** Things that belong to the tiles: ruins, quicksand and the lightning warning. */
    private void drawGround(Canvas c) {
        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.COLS; col++) {
                float x = GX + col * CELL, y = GY + row * CELL;
                if (game.ruins[row][col]) {
                    box(c, x + 12, y + 80, 92, 28, 8, 0x80000000);
                    box(c, x + 18, y + 66, 80, 30, 6, 0xff9e9e9e);
                    box(c, x + 32, y + 18, 46, 56, 6, 0xffbdbdbd);
                    box(c, x + 38, y + 18, 9, 56, 3, 0xffeeeeee);
                    box(c, x + 62, y + 18, 9, 56, 3, 0xff8a8a8a);
                    box(c, x + 24, y + 8, 62, 16, 4, 0xffe0e0e0);
                }
                if (game.sand[row][col] > 0) {
                    boolean warning = game.sand[row][col] > 9;
                    for (int i = 0; i < 4; i++)
                        box(c, x + 8 + i * 13, y + 20 + i * 10, 100 - i * 26, 76 - i * 20, 38 - i * 10,
                                i % 2 == 0 ? 0xc0c28f4a : 0xc08d6233);
                    if (warning && (int) (clock * 6) % 2 == 0) text(c, "!", x + 57, y + 72, 56, 0xffff1744, true);
                }
            }
        }
        if (game.strikeRow >= 0) {
            float x = GX + game.strikeCol * CELL, y = GY + game.strikeRow * CELL;
            box(c, x + 4, y + 4, CELL - 8, CELL - 8, 20, (int) (clock * 8) % 2 == 0 ? 0xb0ffee58 : 0x60ffee58);
        }
    }

    private void drawVariant(Canvas c, Game.Monster m, float x, float y, float size) {
        float k = size / 100f;
        if (m.variant == 1) {
            box(c, x - 25 * k, y - 60 * k, 50 * k, 24 * k, 12 * k, 0xff2b1b2e);
            box(c, x - 22 * k, y - 58 * k, 44 * k, 19 * k, 10 * k, 0xff90a4ae);
            box(c, x - 30 * k, y - 43 * k, 60 * k, 8 * k, 4 * k, 0xffcfd8dc);
        } else if (m.variant == 2) {
            box(c, x - 24 * k, y - 46 * k, 48 * k, 9 * k, 4 * k, 0xffff1744);
            for (int i = 0; i < 3; i++)
                box(c, x + (36 + i * 7) * k, y - (10 - i * 17) * k, 26 * k, 4, 2, 0xb0ffffff);
        } else if (m.variant == 3) {
            star(c, x, y - 58 * k, 10 * k, 0xffffca28);
        } else {
            star(c, x - 16 * k, y - 56 * k, 9 * k, 0xffff5252);
            star(c, x + 16 * k, y - 56 * k, 9 * k, 0xffff5252);
        }
    }

    private void drawEffects(Canvas c) {
        for (Game.Effect e : game.effects) {
            float x = GX + e.x * CELL, y = GY + (e.row + .5f) * CELL;
            float fade = Math.max(0, 1 - e.age / .6f);
            int a = (int) (220 * fade);
            p.setStyle(Paint.Style.FILL);
            if (e.kind == 0) {
                p.setColor(((a / 2) << 24) | 0xff5722);
                c.drawCircle(x, y, 90 + e.age * 260, p);
                p.setColor((a << 24) | 0xffa000);
                c.drawCircle(x, y, 60 + e.age * 180, p);
                star(c, x, y, 110 + e.age * 160, (a << 24) | 0xffee58);
                burst(c, x, y, 18, e.age, 330, 17, a, 0xff7043);
            } else if (e.kind == 1) {
                p.setStyle(Paint.Style.STROKE);
                for (int i = 0; i < 3; i++) {
                    p.setStrokeWidth(12 - i * 3);
                    p.setColor((a << 24) | 0xffd54f);
                    c.drawCircle(x, y, 40 + e.age * 500 - i * 35 + 70, p);
                }
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 4; i++)
                    text(c, "\u266A", x - 90 + i * 60, y - 30 - e.age * 90 - (i % 2) * 25, 40, (a << 24) | 0xffee58, true);
            } else if (e.kind == 2) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(14 * fade);
                p.setColor((a << 24) | 0xffccbc);
                r.set(x, y - 45, x + CELL * 2.6f, y + 45);
                c.drawArc(r, 200, 140 + e.age * 300, false, p);
                p.setStyle(Paint.Style.FILL);
                star(c, x + CELL * 2.4f, y - 12, 34 * fade, (a << 24) | 0xffffff);
            } else if (e.kind == 3) {
                float end = GX + 9.3f * CELL - x;
                box(c, x, y - 24, end, 48, 24, ((a / 4) << 24) | 0xfff59d);
                box(c, x, y - 9, end, 18, 9, ((a * 2 / 3) << 24) | 0xfff59d);
                for (int i = 0; i < 6; i++)
                    star(c, x + (i + e.age) * end / 6.6f, y + (i % 2 == 0 ? -16 : 16), 13 * fade, (a << 24) | 0xffffff);
            } else if (e.kind == 4) {
                for (int i = 0; i < 4; i++)
                    text(c, "+", x - 45 + i * 30, y - 5 - e.age * 90 - (i % 2) * 22, 46, (a << 24) | 0x69f0ae, true);
            } else if (e.kind == 7) {
                for (int i = 0; i < 6; i++) {
                    p.setColor((a << 24) | (i % 2 == 0 ? 0xff5722 : 0xffc107));
                    c.drawCircle(x + i * 38 + e.age * 60, y - e.age * 60 * (i % 3), (16 + i * 3) * fade, p);
                }
            } else if (e.kind == 9) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(16 * fade);
                p.setColor((a << 24) | 0xfff59d);
                starPath.reset();
                starPath.moveTo(x + 30, 122);
                for (int i = 1; i <= 6; i++)
                    starPath.lineTo(x + (i % 2 == 0 ? 22 : -22), 122 + (y - 122) * i / 6);
                c.drawPath(starPath, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x, y, 40 + e.age * 150, p);
                if (e.age < .1f) box(c, 0, 122, W, H - 122, 0, 0x60ffffff);
            } else if (e.kind == 8) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(5);
                p.setColor((a << 24) | 0xe0f7fa);
                for (int i = 0; i < 5; i++) {
                    float wx = x + e.age * 500 + i * 45;
                    r.set(wx, y - 45 + i * 18, wx + 60, y - 15 + i * 18);
                    c.drawArc(r, 120, 200, false, p);
                }
                p.setStyle(Paint.Style.FILL);
            } else if (e.kind == 5) {
                p.setColor(((a / 2) << 24) | 0xffa726);
                c.drawCircle(x, y + 20, 35 + e.age * 160, p);
                burst(c, x, y, 12, e.age, 220, 13, a, 0xffb74d);
            } else {
                p.setColor(((a / 2) << 24) | 0xe1bee7);
                c.drawCircle(x - 15, y - e.age * 40, 24 + e.age * 50, p);
                c.drawCircle(x + 20, y + 5 - e.age * 60, 18 + e.age * 40, p);
                burst(c, x, y, 8, e.age, 190, 9, a, 0xfff176);
            }
        }
    }

    private void health(Canvas c, float x, float y, float k, int color) {
        box(c, x - 32, y, 64, 7, 3, 0xa0000000);
        box(c, x - 32, y, 64 * Math.max(0, k), 7, 3, color);
    }

    private void drawHud(Canvas c) {
        box(c, 0, 0, W, 122, 0, 0xff5d3a1f);
        for (int i = 0; i < 4; i++) box(c, 0, 3 + i * 30, W, 24, 8, i % 2 == 0 ? 0xff7a4f27 : 0xff6e4522);
        box(c, 0, 119, W, 6, 0, 0xff2b1b12);
        box(c, 8, 8, 108, 106, 14, 0xff5d4037);
        grain(c, 62, 40, 15);
        text(c, String.valueOf(game.palay), 62, 98, 34, 0xffffffff, true);
        if (game.conveyor) {
            box(c, 124, 8, 756, 106, 12, 0xff37474f);
            for (int i = 0; i < 14; i++)
                box(c, 132 + (i * 54 + 54 - (clock * 40) % 54) % 740, 100, 26, 8, 4, 0xff90a4ae);
            for (int i = 0; i < game.belt.size(); i++) {
                int t = game.belt.get(i);
                float x = 130 + i * 93;
                box(c, x, 14, 87, 84, 10, selected == i ? 0xffffd54f : 0xfffff3e0);
                sprites.defender(c, t, x + 43, 50, 60, 1, 0);
                text(c, Game.D_NAME[t], x + 43, 93, 12, 0xff3e2723, true);
            }
        }
        for (int i = 0; !game.conveyor && i < picked.size(); i++) {
            int t = picked.get(i);
            float step = cardStep(), x = 124 + i * step, w = step - 6, mid = x + w / 2;
            boolean ready = game.cooldown[t] <= 0 && game.palay >= Game.D_COST[t];
            box(c, x - 2, 6, w + 4, 110, 14, 0xff2b1b12);
            box(c, x, 8, w, 106, 12, selected == t ? 0xffffd54f : 0xfffff3e0);
            sprites.defender(c, t, mid, 48, Math.min(66, w * .7f), 1, 0);
            text(c, Game.D_NAME[t], mid, 92, 13, 0xff3e2723, true);
            text(c, String.valueOf(Game.D_COST[t]), mid, 110, 18, 0xff3e2723, true);
            if (!ready) box(c, x, 8, w, 106, 12, 0x80000000);
            if (game.cooldown[t] > 0)
                box(c, x, 8, w, 106 * game.cooldown[t] / Game.D_RECHARGE[t], 12, 0x90000000);
        }
        box(c, 884, 8, 96, 106, 12, selected == SHOVEL ? 0xffffd54f : 0xff8d6e63);
        text(c, "Remove", 932, 98, 20, 0xffffffff, true);
        text(c, "X", 932, 62, 50, 0xffffffff, true);
        text(c, level == 0 ? "Endless: " + (int) game.time + "s" : "Level " + (Game.book(level) + 1) + "-" + Game.page(level), 1045, 40, 22, 0xffffffff, true);
        if (level != 0) {
            box(c, 990, 56, 112, 16, 8, 0xff000000);
            box(c, 990, 56, 112 * game.progress(), 16, 8, 0xffef5350);
        }
        button(c, fast ? "2x" : "1x", 1114, 24, 70, 70, fast ? 0xffef6c00 : 0xff546e7a);
        button(c, "II", 1196, 24, 70, 70, 0xff546e7a);
    }

    private void drawOverlay(Canvas c) {
        box(c, 0, 0, W, H, 0, 0xb0000000);
        box(c, 340, 140, 600, 440, 28, 0xff263238);
        String title = game.won ? (level == Game.LEVELS ? "The moon is saved!"
                : Game.isBossLevel(level) ? "Book " + (Game.book(level) + 1) + " complete!" : "Morning has come!")
                : game.lost ? "The barangay fell..." : "Paused";
        text(c, title, 640, 215, 48, 0xffffd54f, true);
        if (game.won && level < Game.LEVELS && Game.newDefender(level + 1) >= 0) {
            int t = Game.newDefender(level + 1);
            sprites.defender(c, t, 640, 275, 90, clock, 0);
            text(c, "New defender: " + Game.D_NAME[t], 640, 355, 28, 0xffa5d6a7, true);
        } else if (paused && !game.won && !game.lost) {
            button(c, "Sound settings", 440, 265, 400, 80, 0xff00838f);
        } else {
            text(c, "Monsters defeated: " + game.kills, 640, 300, 30, 0xffffffff, true);
        }
        String main = game.won ? (level < Game.LEVELS ? "Next level" : "Play again") : game.lost ? "Try again" : "Resume";
        button(c, main, 440, 380, 400, 75, 0xff2e7d32);
        button(c, "Main menu", 440, 475, 400, 75, 0xff546e7a);
    }

    private static final int PER_PAGE = 6;

    private static int pages(int total) { return (total + PER_PAGE - 1) / PER_PAGE; }
    private static int guidePages() { return pages(Game.DEFENDERS) + pages(Game.MONSTERS); }

    private void drawGuide(Canvas c) {
        backdrop(c, book, false);
        boolean def = guidePage < pages(Game.DEFENDERS);
        int first = (def ? guidePage : guidePage - pages(Game.DEFENDERS)) * PER_PAGE;
        int end = Math.min(def ? Game.DEFENDERS : Game.MONSTERS, first + PER_PAGE);
        text(c, def ? "Defenders" : "Monsters", 40, 62, 42, 0xffffd54f, false);
        text(c, "Tap one to hear its sound", 330, 60, 24, 0xffe8eaf6, false);
        for (int i = first; i < end; i++) {
            float y = 80 + (i - first) * 86;
            box(c, 40, y, 1200, 80, 14, 0xd0263238);
            if (def) sprites.defender(c, i, 95, y + 40, 70, clock, 0);
            else sprites.monster(c, i, i == Game.BAKUNAWA ? 80 : 95, y + 42, i == Game.BAKUNAWA ? 50 : 62, clock, false);
            text(c, def ? Game.D_NAME[i] : Game.M_NAME[i], 170, y + 49, 28, 0xffffffff, false);
            text(c, def ? Game.D_DESC[i] : Game.M_DESC[i], 420, y + 47, 22, 0xffcfd8dc, false);
        }
        button(c, "Back", 40, 622, 220, 75, 0xff546e7a);
        button(c, "Previous", 660, 622, 240, 75, 0xff6a1b9a);
        button(c, "Next (" + (guidePage + 1) + "/" + guidePages() + ")", 920, 622, 320, 75, 0xff6a1b9a);
        button(c, def ? "Monsters" : "Defenders", 300, 622, 320, 75, 0xff00838f);
    }

    // ---------- Touch ----------
    private void drag(float x) {
        float value = Math.max(0, Math.min(1, (x - 500) / 420));
        if (dragging == 0) sound.setVolumes(value, sound.effects);
        else sound.setVolumes(sound.musicLevel, value);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked(), i = e.getActionIndex();
        float x = (e.getX(i) - offX) / scale, y = (e.getY(i) - offY) / scale;
        if (dragging >= 0) {
            drag(x);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (dragging == 1) sound.play(Game.S_COLLECT);
                dragging = -1;
            }
        } else if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            tap(x, y);
        }
        invalidate();
        return true;
    }

    private void tap(float x, float y) {
        if (screen == MENU) {
            int open = unlockedLevel();
            sound.play(Game.S_CLICK);
            if (in(x, y, 250, 115, 80, 64)) book = Math.max(0, book - 1);
            else if (in(x, y, 950, 115, 80, 64)) book = Math.min(Game.BOOKS - 1, book + 1);
            else if (in(x, y, 40, 40, 150, 160)) tell(MENU, TIPS[(int) (clock * 7) % TIPS.length]);
            else if (in(x, y, 40, 600, 190, 80)) { guidePage = 0; screen = GUIDE; }
            else if (in(x, y, 245, 600, 250, 80)) { hallPage = 0; screen = HALL; }
            else if (open >= 6 && in(x, y, 510, 600, 500, 80)) openPick(Game.ENDLESS);
            else if (in(x, y, 1025, 600, 215, 80)) openSettings(MENU);
            for (int i = 0; screen == MENU && i < Game.PER_BOOK; i++) {
                int n = book * Game.PER_BOOK + i + 1;
                if (n <= open && in(x, y, 100 + (i % 4) * 275, 240 + (i / 4) * 115, 255, 100)) openPick(n);
            }
        } else if (screen == STORY) {
            if (in(x, y, 1040, 600, 200, 80)) { endStory(); return; }
            if (storyTime * 45 < story[storyLine].replace("{name}", nickname()).length()) {
                storyTime = 99;
            } else if (storyLine + 1 < story.length) {
                storyLine++;
                storyTime = 0;
                sound.play(Game.S_TALK);
            } else {
                endStory();
            }
        } else if (screen == HALL) {
            sound.play(Game.S_CLICK);
            if (in(x, y, 40, 622, 220, 75)) screen = MENU;
            else if (in(x, y, 920, 622, 320, 75))
                hallPage = (hallPage + 1) % ((Achievements.LIST.length + HALL_ROWS - 1) / HALL_ROWS);
        } else if (screen == SETTINGS) {
            if (in(x, y, 470, 165, 480, 70)) { dragging = 0; drag(x); }
            else if (in(x, y, 470, 255, 480, 70)) { dragging = 1; drag(x); }
            else {
                sound.play(Game.S_CLICK);
                if (in(x, y, 40, 622, 220, 75)) screen = settingsReturn;
                else if (in(x, y, 300, 360, 680, 75)) askNickname();
                else if (in(x, y, 300, 455, 330, 75) && settingsReturn == MENU) tellIntro();
                else if (in(x, y, 650, 455, 330, 75)) askCode();
            }
        } else if (screen == GUIDE) {
            boolean def = guidePage < pages(Game.DEFENDERS);
            int first = (def ? guidePage : guidePage - pages(Game.DEFENDERS)) * PER_PAGE;
            int end = Math.min(def ? Game.DEFENDERS : Game.MONSTERS, first + PER_PAGE);
            for (int i = first; i < end; i++)
                if (in(x, y, 40, 80 + (i - first) * 86, 1200, 80)) {
                    sound.play((def ? Game.S_DEFENDER : Game.S_MONSTER) + i);
                    return;
                }
            sound.play(Game.S_CLICK);
            if (in(x, y, 40, 622, 220, 75)) screen = MENU;
            else if (in(x, y, 920, 622, 320, 75)) guidePage = (guidePage + 1) % guidePages();
            else if (in(x, y, 660, 622, 240, 75)) guidePage = (guidePage + guidePages() - 1) % guidePages();
            else if (in(x, y, 300, 622, 320, 75)) guidePage = def ? pages(Game.DEFENDERS) : 0;
        } else if (screen == PICK) {
            sound.play(Game.S_CLICK);
            int n = Game.unlockedCount(level);
            if (!Game.isConveyor(level)) {
                if (n > PICK_PAGE && in(x, y, 1060, 35, 180, 62)) { pickPage = 1 - pickPage; return; }
                for (int i = pickPage * PICK_PAGE; i < Math.min(n, (pickPage + 1) * PICK_PAGE); i++) {
                    if (!in(x, y, pickX(i), pickY(i), 128, 109)) continue;
                    if (picked.contains(i)) picked.remove(Integer.valueOf(i));
                    else if (picked.size() < required() && allowed(i)) picked.add(i);
                    return;
                }
            }
            if (in(x, y, 25, 615, 170, 80)) screen = MENU;
            else if (in(x, y, 1065, 615, 190, 80) && ready()) start();
        } else {
            tapPlay(x, y);
        }
    }

    private static final String[] TIPS = {
            "Palay early, {name}. A hungry watch is a sleepy watch.",
            "Bawang in front, shooters behind. My grandmother taught me that.",
            "Flying monsters laugh at brooms. Bring salt!",
            "Armored ones wear helmets. Fire from a Sulo does not care.",
            "A Sili Bomb solves many problems. Too many, says my wife.",
            "Visit the Barangay Hall. I polish your trophies myself. Sometimes."};

    private void tapPlay(float x, float y) {
        if (paused || game.won || game.lost) {
            sound.play(Game.S_CLICK);
            if (paused && !game.won && !game.lost) {
                if (in(x, y, 440, 265, 400, 80)) { openSettings(PLAY); return; }
            }
            if (in(x, y, 440, 380, 400, 75)) {
                if (game.won && level < Game.LEVELS) openPick(level + 1);
                else if (game.won || game.lost) openPick(level);
                else paused = false;
            } else if (in(x, y, 440, 475, 400, 75)) {
                screen = MENU;
            }
            return;
        }
        if (in(x, y, 1196, 24, 70, 70)) { paused = true; return; }
        if (in(x, y, 1114, 24, 70, 70)) { fast = !fast; return; }
        if (y < 122) {
            sound.play(Game.S_CLICK);
            if (game.conveyor)
                for (int i = 0; i < game.belt.size(); i++)
                    if (in(x, y, 130 + i * 93, 14, 87, 84)) selected = selected == i ? -1 : i;
            for (int i = 0; !game.conveyor && i < picked.size(); i++)
                if (in(x, y, 124 + i * cardStep(), 8, cardStep() - 6, 106))
                    selected = selected == picked.get(i) ? -1 : picked.get(i);
            if (in(x, y, 884, 8, 96, 106)) selected = selected == SHOVEL ? -1 : SHOVEL;
            return;
        }
        if (game.envelope != null) {
            float ex = x - (GX + game.envelope.x * CELL), ey = y - (GY + game.envelope.y * CELL);
            if (ex * ex + ey * ey < 60 * 60) { game.openEnvelope(); return; }
        }
        for (Game.Drop d : game.drops) {
            float dx = x - (GX + d.x * CELL), dy = y - (GY + d.y * CELL);
            if (dx * dx + dy * dy < 55 * 55) { game.collect(d); return; }
        }
        if (x < GX || y < GY) return;
        int col = (int) ((x - GX) / CELL), row = (int) ((y - GY) / CELL);
        if (row < Game.ROWS && col < Game.COLS && game.frost[row][col] > 0 && selected != SHOVEL) {
            game.thaw(row, col);
        } else if (selected == SHOVEL) {
            game.remove(row, col);
            selected = -1;
        } else if (selected >= 0 && (game.conveyor
                ? selected < game.belt.size() && game.place(game.belt.get(selected), row, col)
                : game.place(selected, row, col))) {
            selected = -1;
        }
    }
}
