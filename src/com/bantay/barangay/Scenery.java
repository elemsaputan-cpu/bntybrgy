package com.bantay.barangay;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.Random;

/** Painted backgrounds, one look per book, and moving weather. */
final class Scenery {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF r = new RectF();

    private static final int[] SKY_TOP = {0xff0b1340, 0xff14233a, 0xff0d1f2d, 0xff101a38, 0xff24061c, 0xff2a1845, 0xff14386b, 0xff3a1c10, 0xff06182e, 0xff1a0533};
    private static final int[] SKY_LOW = {0xff5a4a9c, 0xff54728c, 0xff2f6b62, 0xff2d6a8f, 0xffb3362c, 0xffd9779f, 0xff7fc4e8, 0xffe09040, 0xff5b9bc4, 0xffd0452f};
    private static final int[] GRASS_A = {0xff5c9e3a, 0xff4f9a5b, 0xff3f7a4e, 0xffc9a86a, 0xff7a4a55, 0xff6a9e5a, 0xffc9c5b8, 0xffdcae63, 0xffd8e8f2, 0xff6d5a78};
    private static final int[] GRASS_B = {0xff4f8c33, 0xff43874f, 0xff356a44, 0xffbb985c, 0xff6a3f4c, 0xff5d8e4f, 0xffbbb6a8, 0xffcb9c52, 0xffc6dae8, 0xff5d4b68};
    private static final int[] BLADE = {0xff86c753, 0xff7fd08a, 0xff6fae72, 0xffe6cf95, 0xffb56b66, 0xfff8bbd0, 0xff9ccc65, 0xfff0d08a, 0xffffffff, 0xffffca28};

    private void paint(int color) { p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(color); }
    private void box(Canvas c, float x, float y, float w, float h, float round, int color) {
        paint(color); r.set(x, y, x + w, y + h); c.drawRoundRect(r, round, round, p);
    }
    private void dot(Canvas c, float x, float y, float radius, int color) { paint(color); c.drawCircle(x, y, radius, p); }
    private void tri(Canvas c, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        paint(color); path.reset(); path.moveTo(x1, y1); path.lineTo(x2, y2); path.lineTo(x3, y3); path.close();
        c.drawPath(path, p);
    }
    private void gradient(Canvas c, float x, float y, float w, float h, int top, int bottom) {
        paint(top);
        p.setShader(new LinearGradient(0, y, 0, y + h, top, bottom, Shader.TileMode.CLAMP));
        c.drawRect(x, y, x + w, y + h, p);
        p.setShader(null);
    }
    private void glow(Canvas c, float x, float y, float radius, int color) {
        paint(color);
        p.setShader(new RadialGradient(x, y, radius, color, color & 0x00ffffff, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, radius, p);
        p.setShader(null);
    }

    private void moon(Canvas c, int book, float x, float y, float size) {
        int color = book == 4 ? 0xffff6e5a : 0xfffff3c4;
        glow(c, x, y, size * 2.6f, book == 4 ? 0x90ff5040 : 0x70fff3c4);
        dot(c, x, y, size, color);
        dot(c, x - size * .3f, y - size * .2f, size * .2f, 0x20000000);
        dot(c, x + size * .25f, y + size * .3f, size * .14f, 0x20000000);
    }

    private void hut(Canvas c, float x, float y, float s) {
        box(c, x - 30 * s, y - 2 * s, 6 * s, 28 * s, 2, 0xff4e342e);
        box(c, x + 24 * s, y - 2 * s, 6 * s, 28 * s, 2, 0xff4e342e);
        box(c, x - 40 * s, y + 20 * s, 96 * s, 12 * s, 6, 0x60000000);
        tri(c, x + 34 * s, y - 36 * s, x + 50 * s, y - 46 * s, x + 50 * s, y + 4 * s, 0xff6d4320);
        tri(c, x + 34 * s, y - 36 * s, x + 34 * s, y + 12 * s, x + 50 * s, y + 4 * s, 0xff6d4320);
        tri(c, x, y - 70 * s, x + 16 * s, y - 80 * s, x + 66 * s, y - 40 * s, 0xff5d3a1a);
        tri(c, x, y - 70 * s, x + 50 * s, y - 30 * s, x + 66 * s, y - 40 * s, 0xff5d3a1a);
        box(c, x - 36 * s, y - 36 * s, 72 * s, 48 * s, 6 * s, 0xffb07a45);
        for (int i = 1; i < 6; i++) box(c, x - 36 * s + i * 12 * s, y - 36 * s, 2 * s, 48 * s, 1, 0x40000000);
        tri(c, x - 50 * s, y - 30 * s, x + 50 * s, y - 30 * s, x, y - 70 * s, 0xff8a5a2b);
        tri(c, x - 38 * s, y - 36 * s, x + 38 * s, y - 36 * s, x, y - 66 * s, 0xffb9833f);
        glow(c, x, y - 12 * s, 36 * s, 0x90ffd54f);
        box(c, x - 13 * s, y - 24 * s, 26 * s, 24 * s, 5 * s, 0xffffe082);
        box(c, x - 2 * s, y - 24 * s, 4 * s, 24 * s, 1, 0xff8d5524);
        box(c, x - 13 * s, y - 14 * s, 26 * s, 4 * s, 1, 0xff8d5524);
    }

    private void tree(Canvas c, int book, float x, float y, float s) {
        int dark = book == 4 ? 0xff2a0f1d : book == 2 ? 0xff143c34 : 0xff1c4a33;
        box(c, x - 9 * s, y - 20 * s, 18 * s, 60 * s, 6, 0xff3e2723);
        dot(c, x, y - 42 * s, 34 * s, dark);
        dot(c, x - 28 * s, y - 20 * s, 27 * s, dark);
        dot(c, x + 28 * s, y - 20 * s, 27 * s, dark);
        dot(c, x - 8 * s, y - 50 * s, 16 * s, 0x25ffffff);
        if (book == 2) for (int i = -2; i <= 2; i++)
            box(c, x + i * 15 * s, y - 14 * s, 3 * s, (28 + (i & 1) * 14) * s, 2, 0xff2e6b4f);
    }

    private void palm(Canvas c, float x, float y, float s) {
        for (int i = 0; i < 6; i++) box(c, x - 6 * s + i * i * .6f * s, y - i * 16 * s, 12 * s, 19 * s, 5, 0xff6d4c41);
        float tx = x + 15 * s, ty = y - 92 * s;
        for (int i = 0; i < 5; i++) {
            float dx = (float) Math.cos(Math.PI * (1.05 + i * .22)) * 60 * s;
            tri(c, tx, ty, tx + dx, ty - 18 * s + Math.abs(dx) * .35f, tx + dx * .55f, ty + 14 * s, 0xff2e7d52);
        }
        dot(c, tx - 5 * s, ty + 5 * s, 7 * s, 0xff8d6e63);
        dot(c, tx + 6 * s, ty + 6 * s, 7 * s, 0xff795548);
    }

    /** Scenery from far away lands for Books 6 to 10. */
    private void landmark(Canvas c, int book, float x, float y, float s) {
        box(c, x - 40 * s, y - 4 * s, 80 * s, 10 * s, 5, 0x60000000);
        if (book == 5) { // torii gate and blossoms
            box(c, x - 26 * s, y - 70 * s, 9 * s, 70 * s, 3, 0xffd84334);
            box(c, x + 17 * s, y - 70 * s, 9 * s, 70 * s, 3, 0xffd84334);
            box(c, x - 42 * s, y - 82 * s, 84 * s, 11 * s, 5, 0xffb71c1c);
            box(c, x - 32 * s, y - 60 * s, 64 * s, 7 * s, 3, 0xffd84334);
            for (int i = 0; i < 7; i++) dot(c, x - 36 * s + i * 12 * s, y - 94 * s - (i % 2) * 9 * s, 11 * s, 0xfff48fb1);
        } else if (book == 6) { // marble columns
            for (int k = -1; k <= 1; k += 2) {
                float cx = x + k * 20 * s;
                box(c, cx - 11 * s, y - 80 * s, 22 * s, 80 * s, 4, 0xffe8e4da);
                box(c, cx + 3 * s, y - 80 * s, 8 * s, 80 * s, 2, 0xffbcb6a8);
                box(c, cx - 16 * s, y - 88 * s, 32 * s, 10 * s, 3, 0xfff5f2ea);
            }
        } else if (book == 7) { // pyramid
            tri(c, x - 55 * s, y, x, y - 85 * s, x + 8 * s, y, 0xffe0b060);
            tri(c, x + 8 * s, y, x, y - 85 * s, x + 55 * s, y - 10 * s, 0xffa8762f);
        } else if (book == 8) { // snowy pine
            box(c, x - 6 * s, y - 20 * s, 12 * s, 22 * s, 3, 0xff4e342e);
            for (int i = 0; i < 3; i++) {
                float ty = y - 18 * s - i * 26 * s, half = (40 - i * 9) * s;
                tri(c, x - half, ty, x + half, ty, x, ty - 42 * s, 0xff1f5c52);
                tri(c, x - half * .45f, ty - 23 * s, x + half * .45f, ty - 23 * s, x, ty - 42 * s, 0xffffffff);
            }
        } else { // pagoda with lanterns
            for (int i = 0; i < 3; i++) {
                float ty = y - i * 32 * s, half = (36 - i * 7) * s;
                box(c, x - half * .7f, ty - 28 * s, half * 1.4f, 28 * s, 3, 0xffc62828);
                tri(c, x - half * 1.3f, ty - 24 * s, x + half * 1.3f, ty - 24 * s, x, ty - 42 * s, 0xffffb300);
            }
            glow(c, x - 34 * s, y - 40 * s, 18 * s, 0xb0ff7043);
            dot(c, x - 34 * s, y - 40 * s, 8 * s, 0xffff5722);
        }
    }

    /** Full background for the menu screens. */
    void sky(Canvas c, int book) {
        gradient(c, 0, 0, 1280, 720, SKY_TOP[book], SKY_LOW[book]);
        Random rng = new Random(9);
        for (int i = 0; i < 110; i++)
            dot(c, rng.nextInt(1280), rng.nextInt(420), 1 + rng.nextFloat() * 1.8f, 0x90ffffff);
        moon(c, book, 1175, 85, 48);
        int far = Art.mix(SKY_LOW[book], 0xff05080f, .45f);
        for (int i = 0; i < 6; i++) {
            paint(far);
            r.set(i * 250 - 160, 560 + (i % 2) * 40, i * 250 + 220, 900);
            c.drawOval(r, p);
        }
        box(c, 0, 690, 1280, 40, 0, Art.mix(GRASS_B[book], 0xff000000, .5f));
        if (book >= 5) {
            landmark(c, book, 70, 690, 1.6f);
            landmark(c, book, 1205, 690, 1.6f);
        } else if (book == 3) {
            palm(c, 45, 700, 1.4f);
            palm(c, 1225, 705, 1.2f);
        } else {
            tree(c, book, 45, 665, 1.2f);
            tree(c, book, 1240, 660, 1.3f);
        }
    }

    /** The playing field. */
    void field(Canvas c, int book, float gx, float gy, float cell) {
        gradient(c, 0, 0, 1280, 720, SKY_TOP[book], SKY_LOW[book]);
        float right = gx + 9 * cell, bottom = gy + 5 * cell;
        Random rng = new Random(31 + book);
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 9; col++) {
                float x = gx + col * cell, y = gy + row * cell;
                int color = (row + col) % 2 == 0 ? GRASS_A[book] : GRASS_B[book];
                gradient(c, x, y, cell, cell, Art.mix(color, 0xffffffff, .07f), Art.mix(color, 0xff000000, .1f));
                // Raised block: lit top and left edges, shadowed right and front.
                box(c, x, y, cell, 4, 1, 0x40ffffff);
                box(c, x, y, 3, cell, 1, 0x28ffffff);
                box(c, x, y + cell - 8, cell, 8, 2, 0x48000000);
                box(c, x + cell - 4, y, 4, cell, 1, 0x30000000);
                for (int i = 0; i < 9; i++) {
                    float bx = x + 10 + rng.nextInt((int) cell - 20), by = y + 14 + rng.nextInt((int) cell - 22);
                    tri(c, bx - 4, by, bx - 1, by, bx - 6, by - 9, BLADE[book]);
                    tri(c, bx - 1, by, bx + 2, by, bx + 1, by - 12, BLADE[book]);
                    tri(c, bx + 2, by, bx + 5, by, bx + 8, by - 8, BLADE[book]);
                }
                if (rng.nextInt(4) == 0) {
                    float fx = x + 15 + rng.nextInt((int) cell - 30), fy = y + 15 + rng.nextInt((int) cell - 30);
                    if (book == 3) {
                        dot(c, fx, fy, 6, 0xfffbe9e7);
                        dot(c, fx, fy, 2, 0xffd7a98c);
                    } else {
                        int petal = book == 4 ? 0xffff8a65 : rng.nextBoolean() ? 0xffffffff : 0xfff8bbd0;
                        for (int i = 0; i < 5; i++)
                            dot(c, fx + (float) Math.cos(i * 1.257f) * 4, fy + (float) Math.sin(i * 1.257f) * 4, 3, petal);
                        dot(c, fx, fy, 2.6f, 0xffffd54f);
                    }
                }
            }
        }
        // Village side: a dirt path, a bamboo fence and nipa huts.
        gradient(c, 0, gy, gx, bottom - gy + 20, 0xff6d5138, 0xff4b3626);
        for (int i = 0; i < 70; i++) dot(c, rng.nextInt((int) gx), gy + rng.nextInt(575), 2 + rng.nextInt(3), 0x35000000);
        for (int row = 0; row < 5; row++) hut(c, 55, gy + row * cell + 78, .92f);
        for (float y = gy; y < bottom; y += 38) box(c, gx - 8, y, 9, 34, 4, 0xffcfa85a);
        // Far side.
        if (book >= 5) {
            gradient(c, right, gy, 1280 - right, bottom - gy, Art.mix(SKY_LOW[book], 0xff000000, .55f), Art.mix(SKY_TOP[book], 0xff000000, .3f));
            for (int i = 0; i < 3; i++) landmark(c, book, right + 40, gy + 160 + i * 180, .8f);
        } else if (book == 3) {
            gradient(c, right, gy, 1280 - right, bottom - gy, 0xff2a7fa6, 0xff0e3a5c);
            for (int i = 0; i < 24; i++) box(c, right + 8 + rng.nextInt(40), gy + i * 24, 22, 4, 2, 0x70ffffff);
            palm(c, right + 45, gy + 130, .75f);
            palm(c, right + 50, gy + 450, .85f);
        } else {
            gradient(c, right, gy, 1280 - right, bottom - gy, 0xff16352c, 0xff0a1c18);
            for (int i = 0; i < 6; i++) tree(c, book, right + 38 + (i % 2) * 22, gy + 55 + i * 102, 1);
        }
        box(c, gx, bottom, right - gx, 15, 0, Art.mix(GRASS_B[book], 0xff000000, .35f));
        moon(c, book, 1250, gy + 16, 20);
    }

    /** Things that move: fireflies, rain, fog, wind, embers. */
    void weather(Canvas c, int book, float t) {
        for (int i = 0; i < 14; i++) {
            float x = (i * 193 + (float) Math.sin(t * .5f + i) * 70 + 1280) % 1280;
            float y = 150 + (i * 131) % 540 + (float) Math.cos(t * .8f + i * 2) * 30;
            if (book == 4) y = 700 - (t * 30 + i * 90) % 580;
            float a = .5f + .5f * (float) Math.sin(t * 2 + i * 1.7f);
            int color = book == 4 ? 0xff7043 : 0xfff59d;
            if (book == 5) { x = (x + t * 40) % 1280; y = 130 + (t * 50 + i * 90) % 590; color = 0xf8bbd0; a = 1; }
            if (book == 7) { x = 1280 - (t * 260 + i * 130) % 1300; color = 0xffcc80; }
            if (book == 8) { y = 130 + (t * 60 + i * 90) % 590; color = 0xffffff; a = 1; }
            if (book == 9) { y = 700 - (t * 45 + i * 90) % 580; color = 0xff7043; }
            dot(c, x, y, 9, ((int) (a * 45) << 24) | color);
            dot(c, x, y, 3, ((int) (a * 220) << 24) | color);
        }
        if (book == 1) {
            p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(0x70b3e5fc);
            for (int i = 0; i < 90; i++) {
                float x = (i * 157) % 1300, y = (i * 89 + t * 620) % 620 + 100;
                c.drawLine(x, y, x - 6, y + 22, p);
            }
        } else if (book == 3) {
            for (int i = 0; i < 22; i++) {
                float x = 1300 - (t * 420 + i * 211) % 1400, y = 140 + (i * 107) % 560;
                box(c, x, y, 60 + (i % 3) * 30, 3, 2, 0x38ffffff);
            }
            if (t % 9 < .12f) box(c, 0, 0, 1280, 720, 0, 0x45ffffff);
        }
    }

    /** Book 3 fog over the far columns of one lane. */
    void fog(Canvas c, float x, float y, float cell, float t) {
        for (int i = 0; i < 7; i++) {
            float cx = x + i * 48 + (float) Math.sin(t * .7f + i + y) * 14;
            glow(c, cx, y + cell / 2 + (float) Math.cos(t * .5f + i) * 16, 85, 0xd8c4d6dc);
        }
    }
}
