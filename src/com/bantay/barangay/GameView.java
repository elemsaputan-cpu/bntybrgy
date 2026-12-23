package com.bantay.barangay;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Draws every screen and handles touch. The screen is designed as 1280 x 720 and scaled to fit. */
public class GameView extends View {
    private static final int MENU = 0, PICK = 1, PLAY = 2, GUIDE = 3;
    private static final float W = 1280, H = 720, GX = 180, GY = 130, CELL = 115;
    private static final int SLOTS = 7, SHOVEL = -2;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final SharedPreferences prefs;
    private final List<Integer> picked = new ArrayList<Integer>();
    private final Sound sound;
    private Game game;
    private int screen = MENU, level = 1, selected = -1, guidePage = 0;
    private boolean paused, fast, resultSaved;
    private long last;
    private float scale = 1, offX, offY, clock;

    public GameView(Context context) {
        super(context);
        prefs = context.getSharedPreferences("save", Context.MODE_PRIVATE);
        sound = new Sound(context, prefs);
    }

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
        c.drawText(s, x, y, p);
    }

    private void button(Canvas c, String s, float x, float y, float w, float h, int color) {
        box(c, x, y + 5, w, h, 18, 0x60000000);
        box(c, x, y, w, h, 18, color);
        text(c, s, x + w / 2, y + h / 2 + 11, 30, 0xffffffff, true);
    }

    private static boolean in(float px, float py, float x, float y, float w, float h) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    private void grain(Canvas c, float x, float y, float s) {
        box(c, x - s, y - s * 1.3f, s * 2, s * 2.6f, s, 0xffffd54f);
        box(c, x - s * .25f, y - s, s * .5f, s * 2, s * .25f, 0xfffff8e1);
    }

    private void night(Canvas c) {
        c.drawColor(0xff15213f);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xfffff3c4);
        c.drawCircle(1150, 90, 52, p);
        p.setColor(0x80ffffff);
        for (int i = 0; i < 60; i++) c.drawCircle((i * 211) % 1280, (i * 97) % 300, 2, p);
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
        else drawPlay(canvas);
        canvas.restore();
        postInvalidateOnAnimation();
    }

    private void saveResult() {
        resultSaved = true;
        SharedPreferences.Editor e = prefs.edit();
        if (game.won) e.putInt("unlocked", Math.max(unlockedLevel(), Math.min(Game.LEVELS, level + 1)));
        if (level == Game.ENDLESS && (int) game.time > prefs.getInt("best", 0)) e.putInt("best", (int) game.time);
        e.apply();
    }

    private void drawMenu(Canvas c) {
        night(c);
        text(c, "BANTAY BARANGAY", 600, 110, 72, 0xffffd54f, true);
        text(c, "Guard the barangay until morning", 640, 160, 30, 0xffcfd8dc, true);
        Art.defender(c, Game.LOLA, 85, 110, 130, clock, 0);
        Art.monster(c, Game.ASWANG, 1040, 120, 125, clock, false);
        int open = unlockedLevel();
        for (int i = 1; i <= Game.LEVELS; i++) {
            float x = 100 + ((i - 1) % 4) * 275, y = 200 + ((i - 1) / 4) * 125;
            boolean ok = i <= open;
            box(c, x, y, 255, 105, 18, ok ? 0xff2e7d32 : 0xff37474f);
            text(c, "Level " + i, x + 127, y + 45, 34, ok ? 0xffffffff : 0xff78909c, true);
            text(c, ok ? Game.LEVEL_NAME[i] : "Locked", x + 127, y + 80, 22, ok ? 0xffc8e6c9 : 0xff78909c, true);
        }
        button(c, "Guide", 100, 600, 200, 80, 0xff6a1b9a);
        soundButtons(c, 900, 600, 135, 10, "Music", "Sound");
        boolean endless = open >= 6;
        int best = prefs.getInt("best", 0);
        button(c, !endless ? "Endless: reach Level 6" : "Endless Night" + (best > 0 ? "  (best " + best / 60 + "m " + best % 60 + "s)" : ""),
                320, 600, 560, 80, endless ? 0xffc62828 : 0xff37474f);
    }

    private void soundButtons(Canvas c, float x, float y, float w, float gap, String music, String effects) {
        button(c, music + (sound.musicOn ? " \u266A" : " X"), x, y, w, 80, sound.musicOn ? 0xff00838f : 0xff455a64);
        button(c, effects + (sound.effectsOn ? " \u266A" : " X"), x + w + gap, y, w, 80,
                sound.effectsOn ? 0xff00838f : 0xff455a64);
    }

    private void openPick(int chosen) {
        level = chosen;
        picked.clear();
        int n = Game.unlockedCount(level);
        for (int i = 0; i < n && picked.size() < SLOTS; i++) picked.add(i);
        // Always bring the newest defender along.
        if (n > SLOTS && level != Game.ENDLESS) picked.set(SLOTS - 1, n - 1);
        screen = PICK;
    }

    private void drawPick(Canvas c) {
        night(c);
        text(c, (level == 0 ? "" : "Level " + level + ": ") + Game.LEVEL_NAME[level], 40, 60, 40, 0xffffd54f, false);
        text(c, "Tap to choose up to " + SLOTS + " defenders (" + picked.size() + " chosen)", 40, 105, 26, 0xffcfd8dc, false);
        int n = Game.unlockedCount(level);
        for (int i = 0; i < n; i++) {
            float x = 40 + (i % 6) * 202, y = 130 + (i / 6) * 190;
            boolean on = picked.contains(i);
            box(c, x, y, 188, 175, 16, on ? 0xff43a047 : 0xff37474f);
            Art.defender(c, i, x + 94, y + 68, 100, clock, 0);
            text(c, Game.D_NAME[i], x + 94, y + 140, 23, 0xffffffff, true);
            text(c, Game.D_COST[i] + " palay", x + 94, y + 165, 20, 0xffffe082, true);
        }
        text(c, "Coming tonight:", 40, 550, 26, 0xffef9a9a, false);
        List<Integer> foes = Game.monstersFor(level);
        for (int i = 0; i < foes.size(); i++)
            Art.monster(c, foes.get(i), 300 + i * 72, 535, 62, clock, false);
        if (level == Game.LEVELS) text(c, "...and the BAKUNAWA itself.", 40, 590, 22, 0xffef9a9a, false);
        button(c, "Back", 40, 610, 220, 80, 0xff546e7a);
        button(c, "Start!", 960, 610, 280, 80, picked.isEmpty() ? 0xff37474f : 0xffef6c00);
    }

    private void start() {
        game = new Game(level, System.nanoTime());
        selected = -1;
        paused = false;
        resultSaved = false;
        screen = PLAY;
    }

    private void drawPlay(Canvas c) {
        c.drawColor(0xff1b2a41);
        // Houses on the left, field in the middle, forest on the right.
        for (int row = 0; row < Game.ROWS; row++) {
            float y = GY + row * CELL;
            box(c, 12, y + 45, 78, 58, 6, 0xff8d6e63);
            p.setColor(0xffa5422b);
            c.drawRect(4, y + 32, 98, y + 52, p);
            box(c, 38, y + 68, 24, 35, 3, 0xffffd54f);
            for (int col = 0; col < Game.COLS; col++)
                box(c, GX + col * CELL, y, CELL, CELL, 0, (row + col) % 2 == 0 ? 0xff4c7a34 : 0xff43702d);
        }
        box(c, GX + 9 * CELL, GY, W - GX - 9 * CELL, 5 * CELL, 0, 0xff1e3a24);

        for (int row = 0; row < Game.ROWS; row++) {
            float pos = game.carabao[row];
            if (pos != -2) carabao(c, pos < 0 ? GX - 45 : GX + pos * CELL, GY + row * CELL + 65);
        }
        for (Game.Defender d : game.defenders) {
            float x = GX + (d.col + .5f) * CELL, y = GY + (d.row + .5f) * CELL;
            Art.defender(c, d.type, x, y, 100, clock + d.col, d.anim);
            float full = Game.D_HP[d.type];
            if (d.type != Game.SILI && d.hp < full) health(c, x, y + 50, d.hp / full, 0xff66bb6a);
        }
        for (int row = 0; row < Game.ROWS; row++) {
            for (Game.Monster m : game.monsters) {
                if (m.row != row) continue;
                float x = GX + m.x * CELL, y = GY + (row + .5f) * CELL - 5;
                if (m.flies()) y -= 22 + (float) Math.sin(m.age * 3) * 6;
                float size = m.type == Game.BAKUNAWA ? 210 : m.type == Game.BUNGISNGIS || m.type == Game.KAPRE ? 122 : 100;
                Art.monster(c, m.type, x, y, size, m.stun > 0 ? 0 : m.age * (m.eating ? 2 : 1), m.faded);
                if (m.slow > 0) box(c, x - 25, y + 40, 50, 8, 4, 0x9964b5f6);
                if (m.stun > 0) text(c, "* * *", x, y - 48, 30, 0xfffff176, true);
                if (m.hit > 0) box(c, x - 6, y - 6, 12, 12, 6, 0xccffffff);
                if (m.hp < Game.M_HP[m.type])
                    health(c, x, y + 52, m.hp / Game.M_HP[m.type], 0xffef5350);
            }
        }
        for (Game.Shot s : game.shots) {
            float x = GX + s.x * CELL, y = GY + (s.row + .4f) * CELL;
            if (s.kind == 3) {
                float k = (s.x - s.startX) / Math.max(.1f, s.targetX - s.startX);
                y -= (float) Math.sin(Math.PI * Math.min(1, k)) * 90;
            }
            int color = s.kind == 0 ? 0xffffffff : s.kind == 1 ? 0xffc6ff00 : s.kind == 2 ? 0xff9e9e9e : 0xffff9800;
            float size = s.kind == 3 ? 18 : s.kind == 2 ? 13 : 10;
            box(c, x - size, y - size, size * 2, size * 2, size, color);
        }
        drawEffects(c);
        for (Game.Drop d : game.drops) {
            float x = GX + d.x * CELL, y = GY + d.y * CELL;
            box(c, x - 30, y - 30, 60, 60, 30, 0x55fff59d);
            grain(c, x - 9, y + 3, 9);
            grain(c, x + 9, y - 3, 9);
        }
        drawHud(c);
        if (game.bannerTime > 0 && !game.won && !game.lost) {
            box(c, 290, 335, 700, 75, 20, 0xc0000000);
            text(c, game.banner, 640, 383, 32, 0xffffffff, true);
        }
        if (paused || game.won || game.lost) drawOverlay(c);
    }

    private void drawEffects(Canvas c) {
        for (Game.Effect e : game.effects) {
            float x = GX + e.x * CELL, y = GY + (e.row + .5f) * CELL;
            int a = (int) (200 * Math.max(0, 1 - e.age / .6f));
            p.setStyle(Paint.Style.FILL);
            if (e.kind == 0) {
                p.setColor((a << 24) | 0xff5722);
                c.drawCircle(x, y, 80 + e.age * 250, p);
            } else if (e.kind == 1) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(12);
                p.setColor((a << 24) | 0xffd54f);
                c.drawCircle(x, y, 40 + e.age * 500, p);
            } else if (e.kind == 2) {
                box(c, x, y - 8, CELL * 2.6f, 16, 8, (a << 24) | 0xd7ccc8);
            } else if (e.kind == 3) {
                box(c, x, y - 14, GX + 9.3f * CELL - x, 28, 14, ((a / 2) << 24) | 0xfff59d);
            } else if (e.kind == 4) {
                text(c, "+", x, y - 30 - e.age * 60, 60, (a << 24) | 0x69f0ae, true);
            } else {
                p.setColor((a << 24) | 0xffa726);
                c.drawCircle(x, y + 20, 30 + e.age * 150, p);
            }
        }
    }

    private void carabao(Canvas c, float x, float y) {
        box(c, x - 34, y - 12, 62, 38, 18, 0xff616161);
        box(c, x - 28, y + 18, 10, 20, 4, 0xff424242);
        box(c, x + 10, y + 18, 10, 20, 4, 0xff424242);
        box(c, x + 16, y - 22, 30, 30, 12, 0xff757575);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(6);
        p.setColor(0xffd7ccc8);
        r.set(x + 6, y - 40, x + 58, y - 8);
        c.drawArc(r, 180, 180, false, p);
        box(c, x + 34, y - 12, 6, 6, 3, 0xff000000);
    }

    private void health(Canvas c, float x, float y, float k, int color) {
        box(c, x - 32, y, 64, 7, 3, 0xa0000000);
        box(c, x - 32, y, 64 * Math.max(0, k), 7, 3, color);
    }

    private void drawHud(Canvas c) {
        box(c, 0, 0, W, 122, 0, 0xff3e2723);
        box(c, 8, 8, 108, 106, 14, 0xff5d4037);
        grain(c, 62, 40, 15);
        text(c, String.valueOf(game.palay), 62, 98, 34, 0xffffffff, true);
        for (int i = 0; i < picked.size(); i++) {
            int t = picked.get(i);
            float x = 124 + i * 108;
            boolean ready = game.cooldown[t] <= 0 && game.palay >= Game.D_COST[t];
            box(c, x, 8, 102, 106, 12, selected == t ? 0xffffd54f : 0xffd7ccc8);
            Art.defender(c, t, x + 51, 48, 66, 0, 0);
            text(c, Game.D_NAME[t], x + 51, 92, 15, 0xff3e2723, true);
            text(c, String.valueOf(Game.D_COST[t]), x + 51, 110, 18, 0xff3e2723, true);
            if (!ready) box(c, x, 8, 102, 106, 12, 0x80000000);
            if (game.cooldown[t] > 0)
                box(c, x, 8, 102, 106 * game.cooldown[t] / Game.D_RECHARGE[t], 12, 0x90000000);
        }
        box(c, 884, 8, 96, 106, 12, selected == SHOVEL ? 0xffffd54f : 0xff8d6e63);
        text(c, "Remove", 932, 98, 20, 0xffffffff, true);
        text(c, "X", 932, 62, 50, 0xffffffff, true);
        text(c, level == 0 ? "Endless: " + (int) game.time + "s" : "Level " + level, 1045, 40, 22, 0xffffffff, true);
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
        String title = game.won ? (level == Game.LEVELS ? "The moon is saved!" : "Morning has come!")
                : game.lost ? "The barangay fell..." : "Paused";
        text(c, title, 640, 215, 48, 0xffffd54f, true);
        if (game.won && level < Game.LEVELS && Game.unlockedCount(level + 1) > Game.unlockedCount(level)) {
            int t = Game.unlockedCount(level + 1) - 1;
            Art.defender(c, t, 640, 275, 90, clock, 0);
            text(c, "New defender: " + Game.D_NAME[t], 640, 355, 28, 0xffa5d6a7, true);
        } else if (paused && !game.won && !game.lost) {
            soundButtons(c, 440, 265, 190, 20, "Music", "Sound");
        } else {
            text(c, "Monsters defeated: " + game.kills, 640, 300, 30, 0xffffffff, true);
        }
        String main = game.won ? (level < Game.LEVELS ? "Next level" : "Play again") : game.lost ? "Try again" : "Resume";
        button(c, main, 440, 380, 400, 75, 0xff2e7d32);
        button(c, "Main menu", 440, 475, 400, 75, 0xff546e7a);
    }

    private void drawGuide(Canvas c) {
        night(c);
        boolean def = guidePage < 2;
        int first = def ? guidePage * 6 : (guidePage - 2) * 6;
        int total = def ? Game.DEFENDERS : Game.MONSTERS;
        int last = guidePage == 3 ? total : Math.min(total, first + 6);
        text(c, def ? "Defenders" : "Monsters", 40, 62, 42, 0xffffd54f, false);
        float rowHeight = guidePage == 3 ? 74 : 86;
        for (int i = first; i < last; i++) {
            float y = 80 + (i - first) * rowHeight;
            box(c, 40, y, 1200, rowHeight - 6, 14, 0xd0263238);
            if (def) Art.defender(c, i, 95, y + rowHeight / 2 - 3, 70, clock, 0);
            else Art.monster(c, i, i == Game.BAKUNAWA ? 80 : 95, y + rowHeight / 2 - 3, i == Game.BAKUNAWA ? 50 : 68, clock, false);
            text(c, def ? Game.D_NAME[i] : Game.M_NAME[i], 170, y + rowHeight / 2 + 7, 28, 0xffffffff, false);
            text(c, def ? Game.D_DESC[i] : Game.M_DESC[i], 420, y + rowHeight / 2 + 5, 22, 0xffcfd8dc, false);
        }
        button(c, "Back", 40, 622, 220, 75, 0xff546e7a);
        button(c, "Next page (" + (guidePage + 1) + "/4)", 920, 622, 320, 75, 0xff6a1b9a);
    }

    // ---------- Touch ----------
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() != MotionEvent.ACTION_DOWN
                && e.getActionMasked() != MotionEvent.ACTION_POINTER_DOWN) return true;
        int i = e.getActionIndex();
        tap((e.getX(i) - offX) / scale, (e.getY(i) - offY) / scale);
        invalidate();
        return true;
    }

    private void tap(float x, float y) {
        if (screen == MENU) {
            if (in(x, y, 900, 600, 135, 80)) { sound.toggleMusic(); return; }
            if (in(x, y, 1045, 600, 135, 80)) { sound.toggleEffects(); sound.play(Game.S_CLICK); return; }
            int open = unlockedLevel();
            for (int i = 1; i <= Math.min(open, Game.LEVELS); i++)
                if (in(x, y, 100 + ((i - 1) % 4) * 275, 200 + ((i - 1) / 4) * 125, 255, 105)) openPick(i);
            if (screen != MENU) { sound.play(Game.S_CLICK); return; }
            if (in(x, y, 100, 600, 200, 80)) { guidePage = 0; screen = GUIDE; sound.play(Game.S_CLICK); }
            else if (open >= 6 && in(x, y, 320, 600, 560, 80)) { openPick(Game.ENDLESS); sound.play(Game.S_CLICK); }
        } else if (screen == GUIDE) {
            sound.play(Game.S_CLICK);
            if (in(x, y, 40, 622, 220, 75)) screen = MENU;
            else if (in(x, y, 920, 622, 320, 75)) guidePage = (guidePage + 1) % 4;
        } else if (screen == PICK) {
            sound.play(Game.S_CLICK);
            for (int i = 0; i < Game.unlockedCount(level); i++) {
                if (!in(x, y, 40 + (i % 6) * 202, 130 + (i / 6) * 190, 188, 175)) continue;
                if (picked.contains(i)) picked.remove(Integer.valueOf(i));
                else if (picked.size() < SLOTS) picked.add(i);
                return;
            }
            if (in(x, y, 40, 610, 220, 80)) screen = MENU;
            else if (in(x, y, 960, 610, 280, 80) && !picked.isEmpty()) start();
        } else {
            tapPlay(x, y);
        }
    }

    private void tapPlay(float x, float y) {
        if (paused || game.won || game.lost) {
            sound.play(Game.S_CLICK);
            if (paused && !game.won && !game.lost) {
                if (in(x, y, 440, 265, 190, 80)) { sound.toggleMusic(); return; }
                if (in(x, y, 650, 265, 190, 80)) { sound.toggleEffects(); return; }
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
            for (int i = 0; i < picked.size(); i++)
                if (in(x, y, 124 + i * 108, 8, 102, 106))
                    selected = selected == picked.get(i) ? -1 : picked.get(i);
            if (in(x, y, 884, 8, 96, 106)) selected = selected == SHOVEL ? -1 : SHOVEL;
            return;
        }
        for (Game.Drop d : game.drops) {
            float dx = x - (GX + d.x * CELL), dy = y - (GY + d.y * CELL);
            if (dx * dx + dy * dy < 55 * 55) { game.collect(d); return; }
        }
        if (x < GX || y < GY) return;
        int col = (int) ((x - GX) / CELL), row = (int) ((y - GY) / CELL);
        if (selected == SHOVEL) {
            game.remove(row, col);
            selected = -1;
        } else if (selected >= 0 && game.place(selected, row, col)) {
            selected = -1;
        }
    }
}
